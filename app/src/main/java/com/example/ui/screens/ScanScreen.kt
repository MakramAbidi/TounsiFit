package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AppLanguage
import com.example.data.model.CustomProduct
import com.example.data.model.FoodCatalogItem
import com.example.data.model.MealType
import com.example.data.model.TounsiFitCatalog
import com.example.ui.components.BrutalistActionButton
import com.example.ui.components.BrutalistCard
import com.example.ui.components.BrutalistPillBadge
import com.example.ui.components.BrutalistViewfinderFrame
import com.example.ui.components.SectionMonoHeader
import com.example.ui.components.SlidingSegmentedControl
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.ui.theme.TounsiFitColors
import com.example.ui.viewmodel.AiScanUiState
import java.util.concurrent.Executors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "ScanScreen"
private const val MAX_DECODE_DIM = 1280

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScanScreen(
    aiScanState: AiScanUiState,
    language: AppLanguage,
    onBack: () -> Unit,
    onAnalyzeBitmap: (Bitmap, String) -> Unit,
    onResetAiState: () -> Unit,
    onLogAiEstimate: (com.example.data.model.AiNutritionEstimate, MealType) -> Unit,
    onFindByBarcode: (String) -> Pair<FoodCatalogItem?, CustomProduct?>,
    onLogCatalogFood: (FoodCatalogItem, Int, MealType) -> Unit,
    onLogCustomProduct: (CustomProduct, Int, MealType) -> Unit,
    onSaveAndLogCustomProduct: (String, String, String, Int, Int, Int, Int, Int, MealType) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var scanMode by remember { mutableIntStateOf(0) } // 0 = AI Photo, 1 = Barcode & Catalog
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraRetryKey by remember { mutableIntStateOf(0) }
    var isCameraReady by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    // Re-check camera permission when returning from Android Settings
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (granted != hasCameraPermission) {
                    hasCameraPermission = granted
                    if (granted) {
                        cameraError = null
                        cameraRetryKey++
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var barcodeInput by remember { mutableStateOf("") }
    var foundCatalogItem by remember { mutableStateOf<FoodCatalogItem?>(null) }
    var foundCustomProduct by remember { mutableStateOf<CustomProduct?>(null) }
    var showNotFoundSheet by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            cameraError = null
            cameraRetryKey++
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) { loadBitmapFromUri(context, uri) }
                if (bmp != null) {
                    capturedBitmap = bmp
                    onAnalyzeBitmap(bmp, "")
                } else {
                    cameraError = "Could not load photo. Please try another image."
                }
            }
        }
    }

    val triggerCapture: () -> Unit = {
        val capture = imageCaptureRef
        if (capture != null && !isCapturing && capturedBitmap == null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            isCapturing = true
            captureBitmapFromCamera(
                context = context,
                imageCapture = capture,
                onCaptured = { bmp ->
                    isCapturing = false
                    capturedBitmap = bmp
                    onAnalyzeBitmap(bmp, "")
                },
                onError = { err ->
                    isCapturing = false
                    cameraError = err
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.navHome,
                            tint = tokens.inkPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = strings.scanTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.inkPrimary
                        )
                        Text(
                            text = "01 / PLATE VISION",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.cobaltAccent
                        )
                    }
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            item {
                SlidingSegmentedControl(
                    options = listOf(strings.aiDishScanTab, strings.barcodeTab),
                    selectedIndex = scanMode,
                    onSelect = { scanMode = it },
                    testTags = listOf("scan_mode_ai", "scan_mode_barcode")
                )
            }

            item {
                AnimatedContent(
                    targetState = scanMode,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                            scaleIn(initialScale = 0.98f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                            .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
                    },
                    label = "scan_mode_content"
                ) { mode ->
                    if (mode == 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            BrutalistCard(
                                containerColor = TounsiFitColors.PitchBlack,
                                borderColor = tokens.border,
                                shadowColor = TounsiFitColors.TunisianRed,
                                cornerRadius = 22.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    SectionMonoHeader(
                                        leftTag = "TOUNSIFIT VISION",
                                        rightTag = "36°48' N / 10°11' E",
                                        tint = TounsiFitColors.CanaryYellow
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    val canTapToCapture = capturedBitmap == null &&
                                        hasCameraPermission &&
                                        cameraError == null &&
                                        isCameraReady &&
                                        !isCapturing

                                    BrutalistViewfinderFrame(
                                        bracketColor = TounsiFitColors.CanaryYellow,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(290.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(TounsiFitColors.DarkSurface)
                                            .border(
                                                width = 1.5.dp,
                                                color = TounsiFitColors.CanaryYellow.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .then(
                                                if (canTapToCapture) {
                                                    Modifier.clickable(onClick = triggerCapture)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    ) {
                                        val previewBmp = capturedBitmap
                                        if (previewBmp != null) {
                                            Image(
                                                bitmap = previewBmp.asImageBitmap(),
                                                contentDescription = strings.scanTitle,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else if (hasCameraPermission && cameraError == null) {
                                            key(cameraRetryKey) {
                                                CameraPreviewBox(
                                                    onImageCaptureReady = { capture ->
                                                        imageCaptureRef = capture
                                                        isCameraReady = capture != null
                                                    },
                                                    onCameraError = { err ->
                                                        isCameraReady = false
                                                        imageCaptureRef = null
                                                        cameraError = err
                                                    }
                                                )
                                            }
                                            if (!isCameraReady) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(TounsiFitColors.PitchBlack.copy(alpha = 0.6f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = TounsiFitColors.CanaryYellow,
                                                        strokeWidth = 3.dp,
                                                        modifier = Modifier.size(32.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(TounsiFitColors.TunisianRedBright.copy(alpha = 0.92f))
                                                    .padding(22.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CameraAlt,
                                                    contentDescription = null,
                                                    tint = TounsiFitColors.CanaryYellow,
                                                    modifier = Modifier.size(44.dp)
                                                )
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Text(
                                                    text = (cameraError ?: strings.cameraPermissionTitle).uppercase(),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontFamily = ArchivoBlackFamily,
                                                    color = TounsiFitColors.CrispWhite,
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = if (cameraError != null) {
                                                        "Tap retry to reconnect the camera, or choose a dish photo from your gallery."
                                                    } else {
                                                        strings.cameraPermissionBody
                                                    },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TounsiFitColors.CreamCanvas,
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(modifier = Modifier.height(14.dp))
                                                if (!hasCameraPermission) {
                                                    BrutalistActionButton(
                                                        text = strings.grantCameraPermission,
                                                        containerColor = TounsiFitColors.CanaryYellow,
                                                        contentColor = TounsiFitColors.PitchBlack,
                                                        pill = true,
                                                        onClick = {
                                                            permissionLauncher.launch(Manifest.permission.CAMERA)
                                                        },
                                                        modifier = Modifier.testTag("grant_camera_button")
                                                    )
                                                } else if (cameraError != null) {
                                                    BrutalistActionButton(
                                                        text = strings.retry,
                                                        containerColor = TounsiFitColors.CanaryYellow,
                                                        contentColor = TounsiFitColors.PitchBlack,
                                                        pill = true,
                                                        onClick = {
                                                            cameraError = null
                                                            isCameraReady = false
                                                            cameraRetryKey++
                                                        },
                                                        modifier = Modifier.testTag("retry_camera_button")
                                                    )
                                                }
                                            }
                                        }

                                        if (isCapturing) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.45f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    color = TounsiFitColors.CanaryYellow,
                                                    strokeWidth = 3.dp
                                                )
                                            }
                                        }

                                        Surface(
                                            color = TounsiFitColors.PitchBlack.copy(alpha = 0.86f),
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(14.dp)
                                        ) {
                                            Text(
                                                text = when {
                                                    capturedBitmap != null -> "CAPTURED"
                                                    isCapturing -> "CAPTURING..."
                                                    else -> strings.tapToScan
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TounsiFitColors.CanaryYellow,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (capturedBitmap != null) {
                                            BrutalistActionButton(
                                                text = strings.retry,
                                                containerColor = TounsiFitColors.DarkSurfaceElevated,
                                                contentColor = TounsiFitColors.CrispWhite,
                                                borderColor = TounsiFitColors.CreamCanvas.copy(alpha = 0.4f),
                                                shadowColor = TounsiFitColors.CanaryYellow,
                                                onClick = {
                                                    capturedBitmap = null
                                                    isCameraReady = false
                                                    cameraError = null
                                                    onResetAiState()
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else if (hasCameraPermission && cameraError == null) {
                                            BrutalistActionButton(
                                                text = if (isCapturing) "..." else strings.captureAndAnalyze,
                                                containerColor = TounsiFitColors.CanaryYellow,
                                                contentColor = TounsiFitColors.PitchBlack,
                                                borderColor = TounsiFitColors.PitchBlack,
                                                shadowColor = TounsiFitColors.CobaltElectric,
                                                enabled = isCameraReady && !isCapturing,
                                                onClick = triggerCapture,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("analyze_frame_button")
                                            )
                                        }

                                        BrutalistActionButton(
                                            text = strings.pickPhotoFromGallery,
                                            containerColor = TounsiFitColors.CrispWhite,
                                            contentColor = TounsiFitColors.PitchBlack,
                                            borderColor = TounsiFitColors.PitchBlack,
                                            shadowColor = TounsiFitColors.CanaryYellow,
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("pick_photo_button")
                                        )
                                    }
                                }
                            }

                            when (aiScanState) {
                                AiScanUiState.Idle -> {
                                    BrutalistCard(
                                        containerColor = TounsiFitColors.CobaltElectric,
                                        shadowColor = tokens.yellowAccent,
                                        cornerRadius = 18.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            BrutalistPillBadge(
                                                text = "100% TOUNSI • ZERO GUESSWORK",
                                                containerColor = TounsiFitColors.CanaryYellow,
                                                contentColor = TounsiFitColors.PitchBlack
                                            )
                                            Text(
                                                text = strings.mediterraneanTipBody,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TounsiFitColors.CrispWhite
                                            )
                                        }
                                    }
                                }

                                AiScanUiState.Analyzing -> {
                                    BrutalistCard(
                                        containerColor = TounsiFitColors.CanaryYellow,
                                        cornerRadius = 18.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(18.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(26.dp),
                                                color = TounsiFitColors.PitchBlack,
                                                strokeWidth = 3.dp
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Text(
                                                text = strings.analyzingWithAi,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TounsiFitColors.PitchBlack
                                            )
                                        }
                                    }
                                }

                                is AiScanUiState.Error -> {
                                    BrutalistCard(
                                        containerColor = TounsiFitColors.TunisianRed,
                                        cornerRadius = 18.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = aiScanState.message,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            BrutalistActionButton(
                                                text = strings.retry,
                                                containerColor = TounsiFitColors.CanaryYellow,
                                                contentColor = TounsiFitColors.PitchBlack,
                                                pill = true,
                                                onClick = {
                                                    val bmp = capturedBitmap
                                                    if (bmp != null) onAnalyzeBitmap(bmp, "") else onResetAiState()
                                                }
                                            )
                                        }
                                    }
                                }

                                is AiScanUiState.Result -> {
                                    AiResultLogCard(
                                        estimate = aiScanState.estimate,
                                        onLog = { editedEstimate, slot ->
                                            onLogAiEstimate(editedEstimate, slot)
                                            capturedBitmap = null
                                            isCameraReady = false
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            BrutalistCard(
                                containerColor = tokens.cardSurface,
                                cornerRadius = 18.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = barcodeInput,
                                        onValueChange = { barcodeInput = it.filter(Char::isDigit).take(20) },
                                        leadingIcon = { Icon(Icons.Rounded.QrCode2, contentDescription = null) },
                                        placeholder = { Text(strings.enterBarcodeHint) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("barcode_input")
                                    )
                                    BrutalistActionButton(
                                        text = strings.lookupBarcode,
                                        enabled = barcodeInput.length >= 4,
                                        onClick = {
                                            val (cat, cust) = onFindByBarcode(barcodeInput)
                                            if (cat != null) {
                                                foundCatalogItem = cat
                                            } else if (cust != null) {
                                                foundCustomProduct = cust
                                            } else {
                                                showNotFoundSheet = true
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lookup_barcode_button")
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = strings.quickTunisianProducts,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tokens.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TounsiFitCatalog.foods.filter { it.barcode.isNotBlank() }.forEach { item ->
                                        Surface(
                                            onClick = { foundCatalogItem = item },
                                            shape = RoundedCornerShape(12.dp),
                                            color = tokens.cardSurface,
                                            border = BorderStroke(1.2.dp, tokens.border.copy(alpha = 0.25f))
                                        ) {
                                            Text(
                                                text = "${item.localizedName(language)} (${item.brand})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = tokens.inkPrimary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    val catItem = foundCatalogItem
    val custItem = foundCustomProduct
    if (catItem != null || custItem != null) {
        ModalBottomSheet(
            onDismissRequest = {
                foundCatalogItem = null
                foundCustomProduct = null
            },
            containerColor = tokens.cardSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            var grams by remember { mutableIntStateOf(catItem?.defaultServingGrams ?: 100) }
            var selectedSlot by remember { mutableStateOf(MealType.LUNCH) }
            val name = catItem?.localizedName(language) ?: custItem!!.name
            val brand = catItem?.brand ?: custItem!!.brand
            val cal100 = catItem?.caloriesPer100g ?: custItem!!.caloriesPer100g
            val pro100 = catItem?.proteinPer100g ?: custItem!!.proteinPer100g
            val carb100 = catItem?.carbsPer100g ?: custItem!!.carbsPer100g
            val fat100 = catItem?.fatsPer100g ?: custItem!!.fatsPer100g
            val factor = grams / 100.0

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = name.uppercase(), style = MaterialTheme.typography.headlineSmall, color = tokens.inkPrimary)
                if (brand.isNotBlank()) {
                    Text(text = brand, style = MaterialTheme.typography.labelMedium, color = tokens.inkMuted)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(tokens.yellowAccent)
                        .border(1.2.dp, tokens.border.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "${(cal100 * factor).toInt()} KCAL • P ${(pro100 * factor).toInt()}G • C ${(carb100 * factor).toInt()}G • F ${(fat100 * factor).toInt()}G",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.onYellowAccent
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(50, 100, 150, 200).forEach { option ->
                        FilterChip(
                            selected = grams == option,
                            onClick = { grams = option },
                            label = { Text("${option}g") },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tokens.yellowAccent,
                                selectedLabelColor = tokens.onYellowAccent
                            )
                        )
                    }
                }
                MealSlotChipRow(selectedSlot = selectedSlot, onSelect = { selectedSlot = it })
                BrutalistActionButton(
                    text = strings.addToMeal,
                    onClick = {
                        catItem?.let { onLogCatalogFood(it, grams, selectedSlot) }
                        custItem?.let { onLogCustomProduct(it, grams, selectedSlot) }
                        foundCatalogItem = null
                        foundCustomProduct = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showNotFoundSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotFoundSheet = false },
            containerColor = tokens.cardSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            var name by remember { mutableStateOf("") }
            var brand by remember { mutableStateOf("") }
            var cal by remember { mutableStateOf("180") }
            var pro by remember { mutableStateOf("22") }
            var carb by remember { mutableStateOf("0") }
            var fat by remember { mutableStateOf("10") }
            var slot by remember { mutableStateOf(MealType.LUNCH) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.productNotFoundTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = tokens.inkPrimary
                )
                Text(
                    text = "${strings.productNotFoundSubtitle} (#${barcodeInput})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkMuted
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.productNameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text(strings.brandLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(text = strings.nutritionPer100g, style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cal,
                        onValueChange = { cal = it.filter(Char::isDigit) },
                        label = { Text(strings.caloriesLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pro,
                        onValueChange = { pro = it.filter(Char::isDigit) },
                        label = { Text(strings.protein) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carb,
                        onValueChange = { carb = it.filter(Char::isDigit) },
                        label = { Text(strings.carbs) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter(Char::isDigit) },
                        label = { Text(strings.fats) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                MealSlotChipRow(selectedSlot = slot, onSelect = { slot = it })
                BrutalistActionButton(
                    text = strings.saveAndLog,
                    enabled = name.isNotBlank(),
                    onClick = {
                        onSaveAndLogCustomProduct(
                            barcodeInput,
                            name,
                            brand,
                            cal.toIntOrNull() ?: 0,
                            pro.toIntOrNull() ?: 0,
                            carb.toIntOrNull() ?: 0,
                            fat.toIntOrNull() ?: 0,
                            100,
                            slot
                        )
                        showNotFoundSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AiResultLogCard(
    estimate: com.example.data.model.AiNutritionEstimate,
    onLog: (com.example.data.model.AiNutritionEstimate, MealType) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    var selectedSlot by remember { mutableStateOf(MealType.LUNCH) }
    var editedName by remember(estimate) { mutableStateOf(estimate.name) }
    var editedGrams by remember(estimate) { mutableStateOf(estimate.servingGrams.toString()) }
    var editedCalories by remember(estimate) { mutableStateOf(estimate.calories.toString()) }
    var editedProtein by remember(estimate) { mutableStateOf(estimate.proteinG.toString()) }
    var editedCarbs by remember(estimate) { mutableStateOf(estimate.carbsG.toString()) }
    var editedFats by remember(estimate) { mutableStateOf(estimate.fatsG.toString()) }

    val (confidenceLabel, confidenceColor) = when (estimate.confidence.uppercase()) {
        "HIGH" -> strings.confidenceHigh to TounsiFitColors.CobaltElectric
        "LOW" -> strings.confidenceLow to TounsiFitColors.TunisianRed
        else -> strings.confidenceMedium to TounsiFitColors.CanaryYellow
    }

    BrutalistCard(
        containerColor = tokens.cardSurface,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = tokens.cobaltAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.aiResultTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.cobaltAccent
                    )
                }
                Surface(
                    color = confidenceColor,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.2.dp, tokens.border.copy(alpha = 0.25f)),
                    modifier = Modifier.testTag("ai_confidence_badge")
                ) {
                    Text(
                        text = confidenceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (confidenceColor == TounsiFitColors.CanaryYellow) TounsiFitColors.PitchBlack else Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Tilted punchy result sticker matching tounsifit.me ("BRIK: 310 kcal")
            Surface(
                color = TounsiFitColors.CrispWhite,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, TounsiFitColors.PitchBlack),
                modifier = Modifier
                    .rotate(-1.2f)
                    .padding(vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${editedName.ifBlank { estimate.name }.uppercase()}:",
                        style = MaterialTheme.typography.labelMedium,
                        color = TounsiFitColors.PitchBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TounsiFitColors.CanaryYellow)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${editedCalories.ifBlank { "0" }} kcal",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = ArchivoBlackFamily,
                            color = TounsiFitColors.PitchBlack
                        )
                    }
                }
            }

            if (estimate.brandOrOrigin.isNotBlank()) {
                Text(
                    text = estimate.brandOrOrigin,
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkMuted
                )
            }

            OutlinedTextField(
                value = editedName,
                onValueChange = { editedName = it },
                label = { Text(strings.productNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_edit_name")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = editedGrams,
                    onValueChange = { editedGrams = it.filter(Char::isDigit).take(4) },
                    label = { Text(strings.servingGrams) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = editedCalories,
                    onValueChange = { editedCalories = it.filter(Char::isDigit).take(5) },
                    label = { Text(strings.caloriesLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = editedProtein,
                    onValueChange = { editedProtein = it.filter(Char::isDigit).take(4) },
                    label = { Text(strings.protein) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = editedCarbs,
                    onValueChange = { editedCarbs = it.filter(Char::isDigit).take(4) },
                    label = { Text(strings.carbs) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = editedFats,
                    onValueChange = { editedFats = it.filter(Char::isDigit).take(4) },
                    label = { Text(strings.fats) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = strings.editBeforeLogging,
                style = MaterialTheme.typography.labelSmall,
                color = tokens.inkMuted
            )

            if (estimate.notes.isNotBlank()) {
                Text(
                    text = estimate.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkMuted
                )
            }

            MealSlotChipRow(selectedSlot = selectedSlot, onSelect = { selectedSlot = it })
            BrutalistActionButton(
                text = strings.logToMealSlot,
                enabled = editedName.isNotBlank(),
                onClick = {
                    val finalEstimate = estimate.copy(
                        name = editedName.trim().ifBlank { estimate.name },
                        servingGrams = (editedGrams.toIntOrNull() ?: estimate.servingGrams).coerceIn(1, 5000),
                        calories = (editedCalories.toIntOrNull() ?: estimate.calories).coerceIn(0, 10000),
                        proteinG = (editedProtein.toIntOrNull() ?: estimate.proteinG).coerceIn(0, 1000),
                        carbsG = (editedCarbs.toIntOrNull() ?: estimate.carbsG).coerceIn(0, 1000),
                        fatsG = (editedFats.toIntOrNull() ?: estimate.fatsG).coerceIn(0, 1000)
                    )
                    onLog(finalEstimate, selectedSlot)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("log_ai_result_button")
            )
        }
    }
}

@Composable
private fun MealSlotChipRow(
    selectedSlot: MealType,
    onSelect: (MealType) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MealType.entries.forEach { slot ->
            val label = when (slot) {
                MealType.BREAKFAST -> strings.breakfast
                MealType.LUNCH -> strings.lunch
                MealType.DINNER -> strings.dinner
                MealType.SNACK -> strings.snack
            }
            FilterChip(
                selected = selectedSlot == slot,
                onClick = { onSelect(slot) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = tokens.yellowAccent,
                    selectedLabelColor = tokens.onYellowAccent
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CameraPreviewBox(
    onImageCaptureReady: (ImageCapture?) -> Unit,
    onCameraError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            // COMPATIBLE (TextureView) avoids black/blank SurfaceView rendering inside clipped Compose layouts
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        var isDisposed = false
        var boundProvider: ProcessCameraProvider? = null
        var boundPreview: Preview? = null
        var boundCapture: ImageCapture? = null

        future.addListener({
            if (isDisposed) return@addListener
            try {
                val cameraProvider = future.get()
                boundProvider = cameraProvider

                val selector = when {
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                        CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> {
                        onCameraError("No camera detected on this device. Use Gallery below.")
                        return@addListener
                    }
                }

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    preview,
                    capture
                )
                boundPreview = preview
                boundCapture = capture
                onImageCaptureReady(capture)
            } catch (e: Exception) {
                Log.w(TAG, "Camera initialization unavailable on this device", e)
                if (!isDisposed) {
                    onCameraError("Camera preview unavailable. Use Gallery below.")
                }
            }
        }, mainExecutor)

        onDispose {
            isDisposed = true
            onImageCaptureReady(null)
            val provider = boundProvider
            if (provider != null) {
                runCatching {
                    val useCases = listOfNotNull(boundPreview, boundCapture).toTypedArray()
                    if (useCases.isNotEmpty()) {
                        provider.unbind(*useCases)
                    } else {
                        provider.unbindAll()
                    }
                }
            }
        }
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
}

private val cameraDecodeExecutor by lazy { Executors.newSingleThreadExecutor() }

private fun captureBitmapFromCamera(
    context: Context,
    imageCapture: ImageCapture,
    onCaptured: (Bitmap) -> Unit,
    onError: (String) -> Unit
) {
    val mainExecutor = ContextCompat.getMainExecutor(context)
    imageCapture.takePicture(
        cameraDecodeExecutor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val decoded = try {
                    val buffer = image.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)
                    val rotation = image.imageInfo.rotationDegrees.toFloat()
                    decodeSampledAndRotate(bytes, rotation, MAX_DECODE_DIM)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to decode captured photo", e)
                    null
                } finally {
                    image.close()
                }
                mainExecutor.execute {
                    if (decoded != null) onCaptured(decoded) else onError("Failed to decode photo")
                }
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e(TAG, "Image capture failed", exception)
                mainExecutor.execute {
                    onError(exception.localizedMessage ?: "Capture failed")
                }
            }
        }
    )
}

private fun decodeSampledAndRotate(
    bytes: ByteArray,
    rotationDegrees: Float,
    maxDimension: Int
): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    val options = BitmapFactory.Options().apply {
        inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
    }
    val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
    if (rotationDegrees == 0f) return raw
    val matrix = Matrix().apply { postRotate(rotationDegrees) }
    val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
    if (rotated !== raw) raw.recycle()
    return rotated
}

private fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DECODE_DIM)
        }
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        } ?: return null

        val rotation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)

        if (rotation == 0f) {
            raw
        } else {
            val matrix = Matrix().apply { postRotate(rotation) }
            val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
            if (rotated !== raw) raw.recycle()
            rotated
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to read picked photo", e)
        null
    }
}

private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
    var sampleSize = 1
    while (width / sampleSize > maxDim * 2 || height / sampleSize > maxDim * 2) {
        sampleSize *= 2
    }
    return sampleSize.coerceAtLeast(1)
}
