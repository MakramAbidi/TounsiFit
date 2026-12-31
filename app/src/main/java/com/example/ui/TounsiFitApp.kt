package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.UserProfile
import com.example.data.repository.AiScanRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.TounsiFitRepository
import com.example.data.repository.UserAppPreferences
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.TounsiBottomBar
import com.example.ui.components.TounsiNavRail
import com.example.ui.components.TounsiRoutes
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MealsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WaterScreen
import com.example.ui.theme.TounsiFitTheme
import com.example.ui.viewmodel.TounsiFitViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun TounsiFitRoot(
    preferencesRepository: PreferencesRepository
) {
    val appPrefs by preferencesRepository.preferencesFlow.collectAsStateWithLifecycle(
        initialValue = UserAppPreferences()
    )
    val darkTheme = appPrefs.isDarkMode ?: isSystemInDarkTheme()
    val strings = remember(appPrefs.language) { stringsForLanguage(appPrefs.language) }
    val layoutDirection = if (appPrefs.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseReady = remember(context) {
        try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }

    CompositionLocalProvider(
        LocalTounsiFitStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        TounsiFitTheme(darkTheme = darkTheme) {
            if (!firebaseReady) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Firebase Config Missing",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "This APK was built without app/google-services.json. Add GOOGLE_SERVICES_JSON and DEBUG_KEYSTORE_BASE64 in GitHub Actions secrets, then rebuild the release.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val auth = remember { Firebase.auth }
                val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
                val user = currentUser
                if (user == null) {
                    AuthScreen(
                        currentLanguage = appPrefs.language,
                        onLanguageSelected = { lang ->
                            scope.launch { preferencesRepository.setLanguage(lang) }
                        },
                        onAuthSuccess = {}
                    )
                } else {
                    key(user.uid) {
                        AuthenticatedTounsiFitApp(
                            currentUser = user,
                            isDarkMode = darkTheme,
                            language = appPrefs.language,
                            isOnboarded = user.uid in appPrefs.onboardedUids,
                            preferencesRepository = preferencesRepository
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedTounsiFitApp(
    currentUser: FirebaseUser,
    isDarkMode: Boolean,
    language: AppLanguage,
    isOnboarded: Boolean,
    preferencesRepository: PreferencesRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: TounsiFitViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TounsiFitViewModel(
                    repository = TounsiFitRepository(db),
                    aiScanRepository = AiScanRepository(),
                    preferencesRepository = preferencesRepository,
                    currentUserId = currentUser.uid,
                    authDisplayName = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "TounsiFit Athlete",
                    authPhotoUrl = currentUser.photoUrl?.toString()
                )
            }
        }
    )

    var hasStepPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val stepPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasStepPermission = granted
    }

    // Real hardware step counter binding when available & permitted
    DisposableEffect(context, hasStepPermission) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        viewModel.setStepSensorAvailable(stepSensor != null)
        val listener = if (stepSensor != null && hasStepPermission) {
            object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val count = event?.values?.firstOrNull()?.toInt() ?: return
                    viewModel.onHardwareStepTotal(count)
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
        } else null

        if (stepSensor != null && listener != null) {
            sensorManager.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose {
            if (listener != null) {
                sensorManager?.unregisterListener(listener)
            }
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: TounsiRoutes.HOME

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(
        id = currentUser.uid,
        userId = currentUser.uid,
        displayName = currentUser.displayName ?: "TounsiFit Athlete",
        photoUrl = currentUser.photoUrl?.toString()
    )
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val selectedDayMealsState by viewModel.selectedDayMealsState.collectAsStateWithLifecycle()
    val recentMeals by viewModel.recentMeals.collectAsStateWithLifecycle()
    val todayStats by viewModel.todayStats.collectAsStateWithLifecycle()
    val allDailyStats by viewModel.allDailyStats.collectAsStateWithLifecycle()
    val challengeProgress by viewModel.challengeProgress.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val customProducts by viewModel.customProducts.collectAsStateWithLifecycle()
    val aiScanState by viewModel.aiScanState.collectAsStateWithLifecycle()
    val hasStepSensor by viewModel.hasStepSensor.collectAsStateWithLifecycle()
    var openRecipesTab by remember { mutableStateOf(false) }

    val navigateTab: (String) -> Unit = { route ->
        if (route != currentRoute) {
            navController.navigate(route) {
                popUpTo(TounsiRoutes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val showMainNav = currentRoute in setOf(
        TounsiRoutes.HOME,
        TounsiRoutes.MEALS,
        TounsiRoutes.SCAN,
        TounsiRoutes.WATER,
        TounsiRoutes.COMMUNITY
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Surface(
                        color = com.example.ui.theme.TounsiFitColors.PitchBlack,
                        contentColor = com.example.ui.theme.TounsiFitColors.CanaryYellow,
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 6.dp,
                        border = androidx.compose.foundation.BorderStroke(1.25.dp, com.example.ui.theme.TounsiFitColors.CanaryYellow.copy(alpha = 0.7f)),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = data.visuals.message.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (showMainNav && !useNavRail) {
                    TounsiBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = navigateTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showMainNav && useNavRail) {
                    TounsiNavRail(
                        currentRoute = currentRoute,
                        onNavigate = navigateTab
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = TounsiRoutes.HOME,
                        enterTransition = {
                            fadeIn(tween(220)) + scaleIn(
                                initialScale = 0.97f,
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                            )
                        },
                        exitTransition = {
                            fadeOut(tween(150))
                        },
                        popEnterTransition = {
                            fadeIn(tween(220)) + slideInHorizontally(
                                initialOffsetX = { -it / 8 },
                                animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                            )
                        },
                        popExitTransition = {
                            fadeOut(tween(160)) + slideOutHorizontally(
                                targetOffsetX = { it / 6 },
                                animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)
                            )
                        }
                    ) {
                        composable(TounsiRoutes.HOME) {
                            HomeScreen(
                                profile = profile,
                                todayStats = todayStats,
                                recentMeals = recentMeals,
                                language = language,
                                hasStepSensor = hasStepSensor,
                                hasStepPermission = hasStepPermission,
                                onOpenProfile = { navController.navigate(TounsiRoutes.PROFILE) },
                                onOpenScanner = { navigateTab(TounsiRoutes.SCAN) },
                                onOpenMeals = {
                                    openRecipesTab = false
                                    navigateTab(TounsiRoutes.MEALS)
                                },
                                onOpenWhatCanICook = {
                                    openRecipesTab = true
                                    navigateTab(TounsiRoutes.MEALS)
                                },
                                onOpenWater = { navigateTab(TounsiRoutes.WATER) },
                                onRequestStepPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        stepPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                    }
                                },
                                onAddManualSteps = { delta -> viewModel.addManualSteps(delta) }
                            )
                        }
                        composable(TounsiRoutes.MEALS) {
                            MealsScreen(
                                selectedDateKey = selectedDateKey,
                                mealsState = selectedDayMealsState,
                                calorieGoal = profile.calorieGoal,
                                language = language,
                                customProducts = customProducts,
                                initialTab = if (openRecipesTab) 1 else 0,
                                onConsumeInitialTab = { openRecipesTab = false },
                                onBack = { navigateTab(TounsiRoutes.HOME) },
                                onPrevDay = { viewModel.selectPreviousDay() },
                                onNextDay = { viewModel.selectNextDay() },
                                onOpenScanner = { navigateTab(TounsiRoutes.SCAN) },
                                onLogCatalogFood = { item, grams, slot ->
                                    viewModel.logCatalogFood(item, grams, slot, language)
                                },
                                onLogRecipe = { recipe, slot ->
                                    viewModel.logTounsiRecipe(recipe, slot, language)
                                },
                                onLogCustomProduct = { prod, grams, slot ->
                                    viewModel.logCustomProduct(prod, grams, slot)
                                },
                                onCreateCustomFoodAndLog = { name, brand, cal, pro, carb, fat, grams, slot ->
                                    viewModel.saveAndLogCustomProduct(
                                        barcode = "",
                                        name = name,
                                        brand = brand,
                                        caloriesPer100g = cal,
                                        proteinPer100g = pro,
                                        carbsPer100g = carb,
                                        fatsPer100g = fat,
                                        servingGrams = grams,
                                        mealType = slot
                                    )
                                },
                                onDeleteMeal = { meal -> viewModel.deleteMeal(meal) }
                            )
                        }
                        composable(TounsiRoutes.SCAN) {
                            ScanScreen(
                                aiScanState = aiScanState,
                                language = language,
                                onBack = { navigateTab(TounsiRoutes.HOME) },
                                onAnalyzeBitmap = { bmp, hint -> viewModel.analyzeFoodBitmap(bmp, hint) },
                                onResetAiState = { viewModel.resetAiScanState() },
                                onLogAiEstimate = { est, slot -> viewModel.logAiEstimate(est, slot) },
                                onFindByBarcode = { code -> viewModel.findCatalogOrCustomByBarcode(code) },
                                onLogCatalogFood = { item, grams, slot ->
                                    viewModel.logCatalogFood(item, grams, slot, language)
                                },
                                onLogCustomProduct = { prod, grams, slot ->
                                    viewModel.logCustomProduct(prod, grams, slot)
                                },
                                onSaveAndLogCustomProduct = { barcode, name, brand, cal, pro, carb, fat, grams, slot ->
                                    viewModel.saveAndLogCustomProduct(
                                        barcode, name, brand, cal, pro, carb, fat, grams, slot
                                    )
                                }
                            )
                        }
                        composable(TounsiRoutes.WATER) {
                            WaterScreen(
                                profile = profile,
                                todayStats = todayStats,
                                allDailyStats = allDailyStats,
                                language = language,
                                onBack = { navigateTab(TounsiRoutes.HOME) },
                                onAddWater = { delta, msg -> viewModel.addWater(delta, msg) },
                                onSaveHydrationGoal = { goalMl, intervalHrs, notifOn ->
                                    viewModel.updateProfileAndGoals(
                                        displayName = profile.displayName,
                                        heightCm = profile.heightCm,
                                        weightKg = profile.weightKg,
                                        age = profile.age,
                                        calorieGoal = profile.calorieGoal,
                                        waterGoalMl = goalMl,
                                        stepGoal = profile.stepGoal,
                                        reminderIntervalHours = intervalHrs,
                                        notificationsEnabled = notifOn
                                    )
                                }
                            )
                        }
                        composable(TounsiRoutes.COMMUNITY) {
                            CommunityScreen(
                                currentUserId = currentUser.uid,
                                profile = profile,
                                todayStats = todayStats,
                                challengeProgress = challengeProgress,
                                leaderboardState = leaderboardState,
                                language = language,
                                onToggleChallenge = { id, joined, ratio ->
                                    viewModel.toggleChallenge(id, joined, ratio)
                                }
                            )
                        }
                        composable(
                            route = TounsiRoutes.PROFILE,
                            enterTransition = {
                                slideInHorizontally(
                                    initialOffsetX = { it / 3 },
                                    animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
                                ) + fadeIn(tween(220))
                            },
                            exitTransition = {
                                fadeOut(tween(140))
                            },
                            popExitTransition = {
                                slideOutHorizontally(
                                    targetOffsetX = { it / 3 },
                                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)
                                ) + fadeOut(tween(160))
                            }
                        ) {
                            ProfileScreen(
                                profile = profile,
                                userEmail = currentUser.email,
                                onBack = { navController.popBackStack() },
                                onOpenSettings = { navController.navigate(TounsiRoutes.SETTINGS) },
                                onSaveProfile = { name, h, w, a, calG, watG, stepG ->
                                    viewModel.updateProfileAndGoals(
                                        displayName = name,
                                        heightCm = h,
                                        weightKg = w,
                                        age = a,
                                        calorieGoal = calG,
                                        waterGoalMl = watG,
                                        stepGoal = stepG,
                                        reminderIntervalHours = profile.reminderIntervalHours,
                                        notificationsEnabled = profile.notificationsEnabled
                                    )
                                },
                                onSignOut = {
                                    signOut(credentialManager, scope)
                                }
                            )
                        }
                        composable(
                            route = TounsiRoutes.SETTINGS,
                            enterTransition = {
                                slideInHorizontally(
                                    initialOffsetX = { it / 3 },
                                    animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
                                ) + fadeIn(tween(220))
                            },
                            popExitTransition = {
                                slideOutHorizontally(
                                    targetOffsetX = { it / 3 },
                                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)
                                ) + fadeOut(tween(160))
                            }
                        ) {
                            SettingsScreen(
                                isDarkMode = isDarkMode,
                                currentLanguage = language,
                                notificationsEnabled = profile.notificationsEnabled,
                                onBack = { navController.popBackStack() },
                                onToggleNotifications = { enabled ->
                                    viewModel.updateProfileAndGoals(
                                        displayName = profile.displayName,
                                        heightCm = profile.heightCm,
                                        weightKg = profile.weightKg,
                                        age = profile.age,
                                        calorieGoal = profile.calorieGoal,
                                        waterGoalMl = profile.waterGoalMl,
                                        stepGoal = profile.stepGoal,
                                        reminderIntervalHours = profile.reminderIntervalHours,
                                        notificationsEnabled = enabled
                                    )
                                },
                                onToggleDarkMode = { dark -> viewModel.setDarkMode(dark) },
                                onSelectLanguage = { lang -> viewModel.setLanguage(lang) }
                            )
                        }
                    }
                }
            }
        }
    }

    val loadedProfile = (profileState as? UiState.Success)?.data
    val needsOnboarding = loadedProfile != null &&
        !isOnboarded &&
        loadedProfile.xp <= 50 &&
        loadedProfile.heightCm == 175 &&
        loadedProfile.weightKg == 72.0

    if (needsOnboarding && loadedProfile != null) {
        OnboardingGoalDialog(
            profile = loadedProfile,
            onSave = { name, h, w, a, calG, watG, stepG ->
                viewModel.updateProfileAndGoals(
                    displayName = name,
                    heightCm = h,
                    weightKg = w,
                    age = a,
                    calorieGoal = calG,
                    waterGoalMl = watG,
                    stepGoal = stepG,
                    reminderIntervalHours = loadedProfile.reminderIntervalHours,
                    notificationsEnabled = loadedProfile.notificationsEnabled
                )
                scope.launch { preferencesRepository.markOnboardingCompleted(currentUser.uid) }
            },
            onSkip = {
                scope.launch { preferencesRepository.markOnboardingCompleted(currentUser.uid) }
            }
        )
    }
}

@Composable
private fun OnboardingGoalDialog(
    profile: UserProfile,
    onSave: (String, Int, Double, Int, Int, Int, Int) -> Unit,
    onSkip: () -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    var name by remember { mutableStateOf(profile.displayName) }
    var height by remember { mutableStateOf(profile.heightCm.toString()) }
    var weight by remember { mutableStateOf(profile.weightKg.toString()) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var calGoal by remember { mutableStateOf(profile.calorieGoal.toString()) }
    var waterGoal by remember { mutableStateOf(profile.waterGoalMl.toString()) }
    var stepGoal by remember { mutableStateOf(profile.stepGoal.toString()) }

    val liveHeight = (height.toIntOrNull() ?: profile.heightCm).coerceIn(80, 250)
    val liveWeight = (weight.toDoubleOrNull() ?: profile.weightKg).coerceIn(25.0, 300.0)
    val liveMeters = liveHeight / 100.0
    val liveBmi = if (liveMeters > 0.0) liveWeight / (liveMeters * liveMeters) else 0.0
    val liveBmiCat = when {
        liveBmi < 18.5 -> strings.bmiUnderweight
        liveBmi < 25.0 -> strings.bmiNormal
        liveBmi < 30.0 -> strings.bmiOverweight
        else -> strings.bmiObese
    }

    AlertDialog(
        onDismissRequest = onSkip,
        shape = RoundedCornerShape(8.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column {
                Text(
                    text = "01 / SETUP",
                    style = MaterialTheme.typography.labelSmall,
                    color = com.example.ui.theme.TounsiFitColors.CobaltElectric
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.onboardingTitle, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    strings.onboardingSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.profileTitle) },
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it.filter(Char::isDigit) },
                        label = { Text(strings.heightLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text(strings.weightLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter(Char::isDigit) },
                        label = { Text(strings.ageLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Surface(
                    color = com.example.ui.theme.TounsiFitColors.CanaryYellow,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, com.example.ui.theme.TounsiFitColors.PitchBlack),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.bmiLabel}: ${String.format(java.util.Locale.US, "%.1f", liveBmi)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = com.example.ui.theme.TounsiFitColors.PitchBlack
                        )
                        Text(
                            text = liveBmiCat,
                            style = MaterialTheme.typography.labelMedium,
                            color = com.example.ui.theme.TounsiFitColors.CobaltElectric
                        )
                    }
                }
                OutlinedTextField(
                    value = calGoal,
                    onValueChange = { calGoal = it.filter(Char::isDigit) },
                    label = { Text(strings.caloriesGoalLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = waterGoal,
                        onValueChange = { waterGoal = it.filter(Char::isDigit) },
                        label = { Text(strings.waterGoalLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stepGoal,
                        onValueChange = { stepGoal = it.filter(Char::isDigit) },
                        label = { Text(strings.stepsGoalLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.ifBlank { profile.displayName },
                        height.toIntOrNull() ?: profile.heightCm,
                        weight.toDoubleOrNull() ?: profile.weightKg,
                        age.toIntOrNull() ?: profile.age,
                        calGoal.toIntOrNull() ?: profile.calorieGoal,
                        waterGoal.toIntOrNull() ?: profile.waterGoalMl,
                        stepGoal.toIntOrNull() ?: profile.stepGoal
                    )
                },
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.testTag("onboarding_save_button")
            ) {
                Text(strings.getStarted)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("onboarding_skip_button")
            ) {
                Text(strings.skipForNow)
            }
        }
    )
}
