package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.components.BrutalistActionButton
import com.example.ui.components.BrutalistCard
import com.example.ui.components.BrutalistPillBadge
import com.example.ui.components.BrutalistViewfinderFrame
import com.example.ui.components.MarqueeTickerBar
import com.example.ui.components.SectionMonoHeader
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.ui.theme.SpaceMonoFamily
import com.example.ui.theme.TounsiFitColors

@Composable
fun AuthScreen(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = coroutineScope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TounsiFitColors.CanaryYellow)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top TOUNSIFIT BETA + Language capsule bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .background(TounsiFitColors.CanaryYellow)
                        .border(2.dp, TounsiFitColors.PitchBlack, RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = TounsiFitColors.CrispWhite,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(2.dp, TounsiFitColors.PitchBlack)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(TounsiFitColors.PitchBlack)
                            )
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = ArchivoBlackFamily,
                                color = TounsiFitColors.PitchBlack
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(TounsiFitColors.PitchBlack)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "BETA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TounsiFitColors.CanaryYellow
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = currentLanguage == lang
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) TounsiFitColors.PitchBlack else TounsiFitColors.CrispWhite)
                                    .border(1.5.dp, TounsiFitColors.PitchBlack, RoundedCornerShape(999.dp))
                                    .clickable { onLanguageSelected(lang) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("auth_lang_${lang.code}")
                            ) {
                                Text(
                                    text = lang.code.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) TounsiFitColors.CanaryYellow else TounsiFitColors.PitchBlack
                                )
                            }
                        }
                    }
                }

                BrutalistPillBadge(
                    text = strings.builtDifferentBadge,
                    containerColor = TounsiFitColors.CanaryYellow,
                    contentColor = TounsiFitColors.PitchBlack,
                    borderColor = TounsiFitColors.PitchBlack,
                    dotColor = TounsiFitColors.TunisianRed
                )

                // Hero display typography
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.heroDisplayLine1,
                        style = MaterialTheme.typography.displayLarge,
                        color = TounsiFitColors.PitchBlack
                    )
                    Text(
                        text = strings.heroDisplayLine2,
                        style = MaterialTheme.typography.displayLarge,
                        color = TounsiFitColors.CobaltElectric
                    )
                }

                Text(
                    text = strings.signInSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TounsiFitColors.PitchBlack,
                    fontWeight = FontWeight.Medium
                )

                // Error alert banner if Google Sign-In fails
                if (errorMessage != null) {
                    BrutalistCard(
                        containerColor = TounsiFitColors.TunisianRed,
                        borderColor = TounsiFitColors.PitchBlack,
                        shadowColor = TounsiFitColors.PitchBlack
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = TounsiFitColors.CrispWhite,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                // Real Google Sign-In CTA right in the hero fold
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(TounsiFitColors.PitchBlack)
                            .border(2.dp, TounsiFitColors.PitchBlack, RoundedCornerShape(999.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = TounsiFitColors.CanaryYellow,
                            strokeWidth = 3.dp
                        )
                    }
                } else {
                    BrutalistActionButton(
                        text = strings.signInWithGoogle,
                        pill = true,
                        containerColor = TounsiFitColors.PitchBlack,
                        contentColor = TounsiFitColors.CanaryYellow,
                        borderColor = TounsiFitColors.PitchBlack,
                        shadowColor = TounsiFitColors.TunisianRed,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_sign_in_button"),
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = coroutineScope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        }
                    )
                }

                // Sample Plate Scanner Mockup (pure visual showcase matching tounsifit.me)
                BrutalistViewfinderFrame(
                    bracketColor = TounsiFitColors.PitchBlack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        BrutalistCard(
                            containerColor = TounsiFitColors.PitchBlack,
                            borderColor = TounsiFitColors.PitchBlack,
                            shadowColor = Color(0xFFCCB000),
                            cornerRadius = 18.dp,
                            shadowOffset = 6.dp
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "TOUNSIFIT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TounsiFitColors.CreamCanvas
                                    )
                                    Text(
                                        text = "SAMPLE SCAN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TounsiFitColors.CanaryYellow
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(144.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(TounsiFitColors.TunisianRedBright),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_food_couscous),
                                        contentDescription = strings.appName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(118.dp)
                                            .clip(CircleShape)
                                            .border(2.5.dp, TounsiFitColors.PitchBlack, CircleShape)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(TounsiFitColors.DarkSurfaceElevated)
                                        .padding(10.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "02 / BRIK À L'OEUF",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TounsiFitColors.CanaryYellow
                                        )
                                        Text(
                                            text = "310 kcal • 13g Protein",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TounsiFitColors.CrispWhite
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(TounsiFitColors.CanaryYellow)
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "📷 ${strings.tapToScan}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = SpaceMonoFamily,
                                        color = TounsiFitColors.PitchBlack
                                    )
                                }
                            }
                        }

                        // Tilted result sticker matching screenshot
                        Surface(
                            color = TounsiFitColors.CrispWhite,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(2.dp, TounsiFitColors.PitchBlack),
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset(x = (-6).dp, y = (-12).dp)
                                .rotate(-6f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = "BRIK:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TounsiFitColors.MutedGrayLight
                                )
                                Text(
                                    text = "310 kcal",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = ArchivoBlackFamily,
                                    color = TounsiFitColors.PitchBlack
                                )
                            }
                        }

                        // Tilted cobalt sticker
                        Surface(
                            color = TounsiFitColors.CobaltElectric,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(2.dp, TounsiFitColors.PitchBlack),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 4.dp, y = (-42).dp)
                                .rotate(5f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = "100% TOUNSI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TounsiFitColors.CanaryYellow
                                )
                                Text(
                                    text = "Zero Guesswork",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TounsiFitColors.CrispWhite
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = TounsiFitColors.PitchBlack, thickness = 1.dp)
                SectionMonoHeader(
                    leftTag = "01 / PLATE VISION",
                    rightTag = "36°48' N / 10°11' E",
                    tint = TounsiFitColors.PitchBlack
                )
            }

            // Full-bleed marquee ticker bar
            MarqueeTickerBar()

            // Electric Cobalt Manifesto Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TounsiFitColors.CobaltElectric)
                    .padding(horizontal = 20.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionMonoHeader(
                        leftTag = strings.manifestoTag,
                        rightTag = "TOUNSIFIT CLUB™ • TN",
                        tint = TounsiFitColors.CrispWhite
                    )
                    Text(
                        text = strings.manifestoHeadline,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TounsiFitColors.CrispWhite
                    )
                    Text(
                        text = strings.manifestoHighlight,
                        style = MaterialTheme.typography.displaySmall,
                        color = TounsiFitColors.CanaryYellow
                    )
                    HorizontalDivider(
                        color = TounsiFitColors.CrispWhite.copy(alpha = 0.45f),
                        thickness = 1.dp
                    )
                    Text(
                        text = strings.manifestoFoot,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = SpaceMonoFamily,
                        color = TounsiFitColors.CrispWhite
                    )
                }
            }

            // Pitch Black Footer Band
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TounsiFitColors.PitchBlack)
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.clubBannerTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = TounsiFitColors.CanaryYellow
                    )
                    Text(
                        text = strings.clubBannerHeadline,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TounsiFitColors.CanaryYellow
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = TounsiFitColors.MutedGrayDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.privacyNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TounsiFitColors.MutedGrayDark,
                            fontSize = 13.sp
                        )
                    }
                    HorizontalDivider(color = TounsiFitColors.DarkHairline)
                    SectionMonoHeader(
                        leftTag = "© 2026 TOUNSIFIT — TUNISIA",
                        rightTag = "BUILT FOR REAL GAINS",
                        tint = TounsiFitColors.MutedGrayDark
                    )
                }
            }
        }
    }
}
