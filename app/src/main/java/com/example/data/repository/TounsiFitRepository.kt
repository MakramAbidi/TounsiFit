package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.ChallengeProgress
import com.example.data.model.CustomProduct
import com.example.data.model.DailyStats
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MealLog
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TounsiFitRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.withFirestoreErrorLogging(
        op: OperationType,
        path: String,
        uid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .withFirestoreErrorLogging(OperationType.GET, docRef.path, userId)
        )
    }

    suspend fun ensureUserProfile(defaultName: String, photoUrl: String?): UserProfile {
        val uid = requireUserId()
        val userRef = db.collection("users").document(uid)
        val boardRef = db.collection("leaderboard").document(uid)
        val cleanName = defaultName.trim().ifBlank { "TounsiFit Athlete" }.take(60)
        try {
            val snap = userRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null) {
                    return existing
                }
            }

            val profilePayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "displayName" to cleanName,
                "heightCm" to 175,
                "weightKg" to 72.0,
                "age" to 28,
                "calorieGoal" to 2200,
                "waterGoalMl" to 2500,
                "stepGoal" to 10000,
                "xp" to 50,
                "streakDays" to 1,
                "reminderIntervalHours" to 2,
                "notificationsEnabled" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!photoUrl.isNullOrBlank()) {
                profilePayload["photoUrl"] = photoUrl.take(500)
            }
            userRef.set(profilePayload).await()

            val boardPayload = mapOf(
                "userId" to uid,
                "isPublic" to true,
                "displayName" to cleanName,
                "level" to 1,
                "xp" to 50,
                "streakDays" to 1,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            boardRef.set(boardPayload).await()

            return UserProfile(
                id = uid,
                userId = uid,
                displayName = cleanName,
                photoUrl = photoUrl,
                xp = 50,
                streakDays = 1
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            throw e
        }
    }

    suspend fun updateUserProfile(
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
        val uid = requireUserId()
        val userRef = db.collection("users").document(uid)
        val boardRef = db.collection("leaderboard").document(uid)
        val cleanName = displayName.trim().ifBlank { "TounsiFit Athlete" }.take(60)
        val validInterval = if (reminderIntervalHours in listOf(1, 2, 4)) reminderIntervalHours else 2
        val updateMap = mapOf(
            "displayName" to cleanName,
            "heightCm" to heightCm.coerceIn(80, 250),
            "weightKg" to weightKg.coerceIn(25.0, 300.0),
            "age" to age.coerceIn(10, 120),
            "calorieGoal" to calorieGoal.coerceIn(800, 6000),
            "waterGoalMl" to waterGoalMl.coerceIn(500, 8000),
            "stepGoal" to stepGoal.coerceIn(1000, 50000),
            "reminderIntervalHours" to validInterval,
            "notificationsEnabled" to notificationsEnabled,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            userRef.update(updateMap).await()
            boardRef.set(
                mapOf(
                    "userId" to uid,
                    "isPublic" to true,
                    "displayName" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            throw e
        }
    }

    fun observeMealsForDate(userId: String, dateKey: String): Flow<List<MealLog>> = flow {
        val path = "users/$userId/mealLogs"
        val query = db.collection("users").document(userId).collection("mealLogs")
            .whereEqualTo("dateKey", dateKey)
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MealLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .withFirestoreErrorLogging(OperationType.LIST, path, userId)
        )
    }

    fun observeRecentMeals(userId: String): Flow<List<MealLog>> = flow {
        val path = "users/$userId/mealLogs"
        val query = db.collection("users").document(userId).collection("mealLogs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(15)
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MealLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .withFirestoreErrorLogging(OperationType.LIST, path, userId)
        )
    }

    suspend fun logMeal(meal: MealLog): String {
        val uid = requireUserId()
        val mealRef = db.collection("users").document(uid).collection("mealLogs").document()
        val statsRef = db.collection("users").document(uid).collection("dailyStats").document(meal.dateKey)
        try {
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to meal.dateKey,
                "mealType" to meal.mealType,
                "name" to meal.name.trim().ifBlank { "Meal" }.take(120),
                "brand" to meal.brand.trim().take(80),
                "barcode" to meal.barcode.trim().take(40),
                "servingGrams" to meal.servingGrams.coerceIn(1, 5000),
                "calories" to meal.calories.coerceIn(0, 10000),
                "proteinG" to meal.proteinG.coerceIn(0, 1000),
                "carbsG" to meal.carbsG.coerceIn(0, 1000),
                "fatsG" to meal.fatsG.coerceIn(0, 1000),
                "source" to meal.source,
                "createdAt" to FieldValue.serverTimestamp()
            )
            mealRef.set(payload).await()
            recomputeDailyNutritionAndAwardXp(uid, meal.dateKey, statsRef, xpBonus = 15)
            return mealRef.id
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, mealRef.path)
            throw e
        }
    }

    suspend fun deleteMeal(meal: MealLog) {
        val uid = requireUserId()
        require(meal.id.isNotBlank()) { "Meal id cannot be blank" }
        val mealRef = db.collection("users").document(uid).collection("mealLogs").document(meal.id)
        val statsRef = db.collection("users").document(uid).collection("dailyStats").document(meal.dateKey)
        try {
            mealRef.delete().await()
            recomputeDailyNutritionAndAwardXp(uid, meal.dateKey, statsRef, xpBonus = 0)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, mealRef.path)
            throw e
        }
    }

    private suspend fun recomputeDailyNutritionAndAwardXp(
        uid: String,
        dateKey: String,
        statsRef: com.google.firebase.firestore.DocumentReference,
        xpBonus: Int
    ) {
        val mealsSnap = db.collection("users").document(uid).collection("mealLogs")
            .whereEqualTo("dateKey", dateKey)
            .get()
            .await()
        val meals = mealsSnap.toObjects(MealLog::class.java)
        val totalCal = meals.sumOf { it.calories }.coerceIn(0, 30000)
        val totalPro = meals.sumOf { it.proteinG }.coerceIn(0, 3000)
        val totalCarbs = meals.sumOf { it.carbsG }.coerceIn(0, 3000)
        val totalFats = meals.sumOf { it.fatsG }.coerceIn(0, 3000)

        val currentStats = statsRef.get().await()
        val existingWater = (currentStats.getLong("waterMl") ?: 0L).toInt()
        val existingSteps = (currentStats.getLong("steps") ?: 0L).toInt()

        statsRef.set(
            mapOf(
                "userId" to uid,
                "dateKey" to dateKey,
                "waterMl" to existingWater,
                "steps" to existingSteps,
                "caloriesIn" to totalCal,
                "proteinG" to totalPro,
                "carbsG" to totalCarbs,
                "fatsG" to totalFats,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        if (xpBonus > 0) {
            awardXp(uid, xpBonus)
        }
    }

    fun observeDailyStats(userId: String, dateKey: String): Flow<DailyStats> = flow {
        val docRef = db.collection("users").document(userId).collection("dailyStats").document(dateKey)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(DailyStats::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: DailyStats(id = dateKey, userId = userId, dateKey = dateKey)
                    } else {
                        DailyStats(id = dateKey, userId = userId, dateKey = dateKey)
                    }
                }
                .withFirestoreErrorLogging(OperationType.GET, docRef.path, userId)
        )
    }

    fun observeAllDailyStats(userId: String): Flow<List<DailyStats>> = flow {
        val path = "users/$userId/dailyStats"
        emitAll(
            db.collection("users").document(userId).collection("dailyStats")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailyStats::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .withFirestoreErrorLogging(OperationType.LIST, path, userId)
        )
    }

    suspend fun addWater(dateKey: String, deltaMl: Int): Int {
        val uid = requireUserId()
        val statsRef = db.collection("users").document(uid).collection("dailyStats").document(dateKey)
        try {
            val snap = statsRef.get().await()
            val prev = if (snap.exists()) {
                snap.toObject(DailyStats::class.java)
            } else null
            val newWater = ((prev?.waterMl ?: 0) + deltaMl).coerceIn(0, 20000)
            statsRef.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "waterMl" to newWater,
                    "steps" to (prev?.steps ?: 0),
                    "caloriesIn" to (prev?.caloriesIn ?: 0),
                    "proteinG" to (prev?.proteinG ?: 0),
                    "carbsG" to (prev?.carbsG ?: 0),
                    "fatsG" to (prev?.fatsG ?: 0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (deltaMl > 0) {
                awardXp(uid, 10)
            }
            return newWater
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, statsRef.path)
            throw e
        }
    }

    suspend fun updateSteps(dateKey: String, steps: Int) {
        val uid = requireUserId()
        val statsRef = db.collection("users").document(uid).collection("dailyStats").document(dateKey)
        try {
            val snap = statsRef.get().await()
            val prev = if (snap.exists()) snap.toObject(DailyStats::class.java) else null
            val coerced = steps.coerceIn(0, 200000)
            if (prev != null && prev.steps == coerced) return
            statsRef.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "waterMl" to (prev?.waterMl ?: 0),
                    "steps" to coerced,
                    "caloriesIn" to (prev?.caloriesIn ?: 0),
                    "proteinG" to (prev?.proteinG ?: 0),
                    "carbsG" to (prev?.carbsG ?: 0),
                    "fatsG" to (prev?.fatsG ?: 0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, statsRef.path)
            throw e
        }
    }

    fun observeChallengeProgress(userId: String): Flow<List<ChallengeProgress>> = flow {
        val path = "users/$userId/challengeProgress"
        emitAll(
            db.collection("users").document(userId).collection("challengeProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChallengeProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .withFirestoreErrorLogging(OperationType.LIST, path, userId)
        )
    }

    suspend fun setChallengeProgress(challengeId: String, joined: Boolean, progressRatio: Double) {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("challengeProgress").document(challengeId)
        try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "challengeId" to challengeId,
                    "joined" to joined,
                    "progressRatio" to progressRatio.coerceIn(0.0, 1.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        val query = db.collection(path).whereEqualTo("isPublic", true)
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                }
                .withFirestoreErrorLogging(OperationType.LIST, path, userId)
        )
    }

    fun observeCustomProducts(userId: String): Flow<List<CustomProduct>> = flow {
        val path = "customProducts"
        val query = db.collection(path).whereEqualTo("isPublic", true)
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CustomProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .withFirestoreErrorLogging(OperationType.LIST, path, userId)
        )
    }

    suspend fun addCustomProduct(product: CustomProduct): String {
        val uid = requireUserId()
        val docRef = db.collection("customProducts").document()
        try {
            docRef.set(
                mapOf(
                    "createdBy" to uid,
                    "isPublic" to true,
                    "barcode" to product.barcode.trim().take(40),
                    "name" to product.name.trim().ifBlank { "Custom Food" }.take(120),
                    "brand" to product.brand.trim().take(80),
                    "caloriesPer100g" to product.caloriesPer100g.coerceIn(0, 1000),
                    "proteinPer100g" to product.proteinPer100g.coerceIn(0, 100),
                    "carbsPer100g" to product.carbsPer100g.coerceIn(0, 100),
                    "fatsPer100g" to product.fatsPer100g.coerceIn(0, 100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            awardXp(uid, 25)
            return docRef.id
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    private suspend fun awardXp(uid: String, deltaXp: Int) {
        val userRef = db.collection("users").document(uid)
        val boardRef = db.collection("leaderboard").document(uid)
        try {
            val snap = userRef.get().await()
            if (!snap.exists()) return
            val currentXp = (snap.getLong("xp") ?: 0L).toInt()
            val newXp = (currentXp + deltaXp).coerceIn(0, 10_000_000)
            val displayName = snap.getString("displayName") ?: "TounsiFit Athlete"
            val streak = (snap.getLong("streakDays") ?: 1L).toInt()
            val newLevel = (newXp / 250) + 1

            userRef.update(
                mapOf(
                    "xp" to newXp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            boardRef.set(
                mapOf(
                    "userId" to uid,
                    "isPublic" to true,
                    "displayName" to displayName,
                    "level" to newLevel,
                    "xp" to newXp,
                    "streakDays" to streak,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
        }
    }
}
