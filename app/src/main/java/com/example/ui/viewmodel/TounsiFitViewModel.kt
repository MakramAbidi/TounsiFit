package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AiNutritionEstimate
import com.example.data.model.AppLanguage
import com.example.data.model.ChallengeProgress
import com.example.data.model.CustomProduct
import com.example.data.model.DailyStats
import com.example.data.model.FoodCatalogItem
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MealLog
import com.example.data.model.MealSource
import com.example.data.model.MealType
import com.example.data.model.TounsiFitCatalog
import com.example.data.model.TounsiRecipe
import com.example.data.model.UserProfile
import com.example.data.repository.AiScanRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.TounsiFitRepository
import com.example.util.DateUtil
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiScanUiState {
    data object Idle : AiScanUiState
    data object Analyzing : AiScanUiState
    data class Result(val estimate: AiNutritionEstimate) : AiScanUiState
    data class Error(val message: String) : AiScanUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class TounsiFitViewModel(
    private val repository: TounsiFitRepository,
    private val aiScanRepository: AiScanRepository,
    private val preferencesRepository: PreferencesRepository,
    val currentUserId: String,
    private val authDisplayName: String,
    private val authPhotoUrl: String?
) : ViewModel() {

    private val todayKey = DateUtil.todayDateKey()

    private val _selectedDateKey = MutableStateFlow(todayKey)
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _aiScanState = MutableStateFlow<AiScanUiState>(AiScanUiState.Idle)
    val aiScanState: StateFlow<AiScanUiState> = _aiScanState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _hasStepSensor = MutableStateFlow(false)
    val hasStepSensor: StateFlow<Boolean> = _hasStepSensor.asStateFlow()

    private var initialSensorSteps: Int? = null

    init {
        viewModelScope.launch {
            try {
                repository.ensureUserProfile(authDisplayName, authPhotoUrl)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to ensure user profile", e)
            }
        }
    }

    private fun <T> Flow<T>.asUiState(defaultErrorMsg: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, defaultErrorMsg, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: defaultErrorMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile>> =
        repository.observeProfile(currentUserId)
            .map { profile ->
                profile ?: UserProfile(
                    id = currentUserId,
                    userId = currentUserId,
                    displayName = authDisplayName.ifBlank { "TounsiFit Athlete" },
                    photoUrl = authPhotoUrl
                )
            }
            .asUiState("Failed to load profile")

    val selectedDayMealsState: StateFlow<UiState<List<MealLog>>> =
        _selectedDateKey.flatMapLatest { dateKey ->
            repository.observeMealsForDate(currentUserId, dateKey)
        }.asUiState("Failed to load meals")

    val todayMealsState: StateFlow<UiState<List<MealLog>>> =
        repository.observeMealsForDate(currentUserId, todayKey)
            .asUiState("Failed to load today's meals")

    val recentMeals: StateFlow<List<MealLog>> =
        repository.observeRecentMeals(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Failed to load recent meals", error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val todayStats: StateFlow<DailyStats> =
        repository.observeDailyStats(currentUserId, todayKey)
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Failed to observe today's stats", error)
                emit(DailyStats(userId = currentUserId, dateKey = todayKey))
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                DailyStats(userId = currentUserId, dateKey = todayKey)
            )

    val allDailyStats: StateFlow<List<DailyStats>> =
        repository.observeAllDailyStats(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Failed to observe daily stats history", error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val challengeProgress: StateFlow<List<ChallengeProgress>> =
        repository.observeChallengeProgress(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Failed to observe challenge progress", error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId)
            .asUiState("Failed to load leaderboard")

    val customProducts: StateFlow<List<CustomProduct>> =
        repository.observeCustomProducts(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Failed to observe custom products", error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    fun selectPreviousDay() {
        _selectedDateKey.value = DateUtil.shiftDateKey(_selectedDateKey.value, -1)
    }

    fun selectNextDay() {
        val next = DateUtil.shiftDateKey(_selectedDateKey.value, 1)
        if (next <= todayKey) {
            _selectedDateKey.value = next
        }
    }

    fun resetToToday() {
        _selectedDateKey.value = todayKey
    }

    fun addWater(deltaMl: Int, formattedConfirmation: String) {
        viewModelScope.launch {
            try {
                repository.addWater(todayKey, deltaMl)
                _snackbarEvents.emit(formattedConfirmation)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.emit(e.localizedMessage ?: "Failed to update water")
            }
        }
    }

    fun setStepSensorAvailable(available: Boolean) {
        _hasStepSensor.value = available
    }

    fun onHardwareStepTotal(totalBootSteps: Int) {
        val baseline = initialSensorSteps ?: totalBootSteps.also { initialSensorSteps = it }
        val sessionSteps = (totalBootSteps - baseline).coerceAtLeast(0)
        val current = todayStats.value.steps
        if (sessionSteps > current) {
            viewModelScope.launch {
                try {
                    repository.updateSteps(todayKey, sessionSteps)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Step sync failed", e)
                }
            }
        }
    }

    fun addManualSteps(delta: Int) {
        viewModelScope.launch {
            try {
                val updated = (todayStats.value.steps + delta).coerceIn(0, 200000)
                repository.updateSteps(todayKey, updated)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.emit(e.localizedMessage ?: "Failed to log steps")
            }
        }
    }

    fun logCatalogFood(item: FoodCatalogItem, servingGrams: Int, mealType: MealType, language: AppLanguage, targetDate: String = _selectedDateKey.value) {
        val factor = servingGrams / 100.0
        val meal = MealLog(
            userId = currentUserId,
            dateKey = targetDate,
            mealType = mealType.name,
            name = item.localizedName(language),
            brand = item.brand,
            barcode = item.barcode,
            servingGrams = servingGrams,
            calories = (item.caloriesPer100g * factor).toInt(),
            proteinG = (item.proteinPer100g * factor).toInt(),
            carbsG = (item.carbsPer100g * factor).toInt(),
            fatsG = (item.fatsPer100g * factor).toInt(),
            source = if (item.barcode.isNotBlank()) MealSource.BARCODE.name else MealSource.CATALOG.name
        )
        logMeal(meal)
    }

    fun logTounsiRecipe(recipe: TounsiRecipe, mealType: MealType, language: AppLanguage, targetDate: String = _selectedDateKey.value) {
        val meal = MealLog(
            userId = currentUserId,
            dateKey = targetDate,
            mealType = mealType.name,
            name = recipe.localizedTitle(language),
            brand = recipe.sourceCredit,
            barcode = "",
            servingGrams = recipe.servingGrams,
            calories = recipe.calories,
            proteinG = recipe.proteinG,
            carbsG = recipe.carbsG,
            fatsG = recipe.fatsG,
            source = MealSource.CATALOG.name
        )
        logMeal(meal)
    }

    fun logCustomProduct(product: CustomProduct, servingGrams: Int, mealType: MealType, targetDate: String = _selectedDateKey.value) {
        val factor = servingGrams / 100.0
        val meal = MealLog(
            userId = currentUserId,
            dateKey = targetDate,
            mealType = mealType.name,
            name = product.name,
            brand = product.brand,
            barcode = product.barcode,
            servingGrams = servingGrams,
            calories = (product.caloriesPer100g * factor).toInt(),
            proteinG = (product.proteinPer100g * factor).toInt(),
            carbsG = (product.carbsPer100g * factor).toInt(),
            fatsG = (product.fatsPer100g * factor).toInt(),
            source = if (product.barcode.isNotBlank()) MealSource.BARCODE.name else MealSource.CUSTOM.name
        )
        logMeal(meal)
    }

    fun logAiEstimate(estimate: AiNutritionEstimate, mealType: MealType) {
        val meal = MealLog(
            userId = currentUserId,
            dateKey = todayKey,
            mealType = mealType.name,
            name = estimate.name,
            brand = estimate.brandOrOrigin,
            barcode = "",
            servingGrams = estimate.servingGrams,
            calories = estimate.calories,
            proteinG = estimate.proteinG,
            carbsG = estimate.carbsG,
            fatsG = estimate.fatsG,
            source = MealSource.AI_SCAN.name
        )
        logMeal(meal)
        _aiScanState.value = AiScanUiState.Idle
    }

    fun logMeal(meal: MealLog) {
        viewModelScope.launch {
            try {
                repository.logMeal(meal)
                _snackbarEvents.emit("+${meal.calories} kcal • ${meal.name}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.emit(e.localizedMessage ?: "Failed to save meal")
            }
        }
    }

    fun deleteMeal(meal: MealLog) {
        viewModelScope.launch {
            try {
                repository.deleteMeal(meal)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.emit(e.localizedMessage ?: "Failed to delete meal")
            }
        }
    }

    fun saveAndLogCustomProduct(
        barcode: String,
        name: String,
        brand: String,
        caloriesPer100g: Int,
        proteinPer100g: Int,
        carbsPer100g: Int,
        fatsPer100g: Int,
        servingGrams: Int,
        mealType: MealType
    ) {
        viewModelScope.launch {
            try {
                val product = CustomProduct(
                    createdBy = currentUserId,
                    isPublic = true,
                    barcode = barcode,
                    name = name,
                    brand = brand,
                    caloriesPer100g = caloriesPer100g,
                    proteinPer100g = proteinPer100g,
                    carbsPer100g = carbsPer100g,
                    fatsPer100g = fatsPer100g
                )
                repository.addCustomProduct(product)
                logCustomProduct(product, servingGrams, mealType, todayKey)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.emit(e.localizedMessage ?: "Failed to save custom product")
            }
        }
    }

    fun analyzeFoodBitmap(bitmap: Bitmap, hint: String = "") {
        viewModelScope.launch {
            _aiScanState.value = AiScanUiState.Analyzing
            val result = aiScanRepository.analyzeFoodImage(bitmap, hint)
            _aiScanState.value = result.fold(
                onSuccess = { AiScanUiState.Result(it) },
                onFailure = { AiScanUiState.Error(it.localizedMessage ?: "AI analysis failed.") }
            )
        }
    }

    fun resetAiScanState() {
        _aiScanState.value = AiScanUiState.Idle
    }

    fun toggleChallenge(challengeId: String, currentlyJoined: Boolean, computedProgress: Double) {
        viewModelScope.launch {
            try {
                repository.setChallengeProgress(
                    challengeId = challengeId,
                    joined = !currentlyJoined,
                    progressRatio = if (!currentlyJoined) computedProgress else 0.0
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.emit(e.localizedMessage ?: "Failed to update challenge")
            }
        }
    }

    fun updateProfileAndGoals(
        displayName: String,
        heightCm: Int,
        weightKg: Double,
        age: Int,
        calorieGoal: Int,
        waterGoalMl: Int,
        stepGoal: Int,
        reminderIntervalHours: Int,
        notificationsEnabled: Boolean
    ) {
        viewModelScope.launch {
            try {
                repository.updateUserProfile(
                    displayName = displayName,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    age = age,
                    calorieGoal = calorieGoal,
                    waterGoalMl = waterGoalMl,
                    stepGoal = stepGoal,
                    reminderIntervalHours = reminderIntervalHours,
                    notificationsEnabled = notificationsEnabled
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.emit(e.localizedMessage ?: "Failed to save profile")
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(enabled)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun findCatalogOrCustomByBarcode(barcode: String): Pair<FoodCatalogItem?, CustomProduct?> {
        val catalogHit = TounsiFitCatalog.findByBarcode(barcode)
        if (catalogHit != null) return catalogHit to null
        val customHit = customProducts.value.firstOrNull { it.barcode.trim() == barcode.trim() }
        return null to customHit
    }

    private companion object {
        const val TAG = "TounsiFitVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
