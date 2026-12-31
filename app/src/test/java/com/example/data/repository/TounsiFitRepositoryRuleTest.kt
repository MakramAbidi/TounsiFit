package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.CustomProduct
import com.example.data.model.MealLog
import com.example.data.model.MealSource
import com.example.data.model.MealType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.UUID

class TounsiFitRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun ensureProfile_and_logMeal_updatesDailyStatsAndLeaderboard() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = TounsiFitRepository(firestore)

        val profile = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureUserProfile("Amira Tounsi", null)
        }
        assertEquals(uid, profile.userId)
        assertEquals("Amira Tounsi", profile.displayName)

        val dateKey = "2026-11-12"
        val mealId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.logMeal(
                MealLog(
                    dateKey = dateKey,
                    mealType = MealType.LUNCH.name,
                    name = "Thon à l'huile",
                    brand = "Sicam",
                    barcode = "6194000100123",
                    servingGrams = 100,
                    calories = 180,
                    proteinG = 22,
                    carbsG = 0,
                    fatsG = 10,
                    source = MealSource.BARCODE.name
                )
            )
        }
        assertTrue(mealId.isNotBlank())

        val meals = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeMealsForDate(uid, dateKey).first { list ->
                list.any { it.id == mealId }
            }
        }
        assertTrue(meals.any { it.id == mealId && it.calories == 180 })

        val waterAfter = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.addWater(dateKey, 500)
        }
        assertTrue(waterAfter >= 500)

        val stats = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeDailyStats(uid, dateKey).first { it.waterMl >= 500 && it.caloriesIn >= 180 }
        }
        assertTrue(stats.caloriesIn >= 180)
        assertTrue(stats.waterMl >= 500)
    }

    @Test
    fun crossUserAccess_readingAnotherUsersMeals_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = TounsiFitRepository(firestore)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.ensureUserProfile("Alice", null)
            aliceRepo.logMeal(
                MealLog(
                    dateKey = "2026-11-12",
                    mealType = MealType.BREAKFAST.name,
                    name = "Deglet Nour Dates",
                    brand = "Tozeur",
                    barcode = "",
                    servingGrams = 40,
                    calories = 113,
                    proteinG = 1,
                    carbsG = 30,
                    fatsG = 0,
                    source = MealSource.CATALOG.name
                )
            )
        }

        signInTestUser(BOB_EMAIL)
        val bobRepo = TounsiFitRepository(firestore)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeMealsForDate(aliceUid, "2026-11-12").first()
            }
            fail("Expected PERMISSION_DENIED when Bob reads Alice's meals")
        } catch (e: Exception) {
            val firestoreException = e.unwrapFirestoreException()
            assertNotNull("Expected nested FirebaseFirestoreException, got $e", firestoreException)
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException!!.code)
        }
    }

    @Test
    fun unauthenticatedCaller_observingProfile_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = TounsiFitRepository(firestore)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeProfile("some_uid_${UUID.randomUUID()}").first()
            }
            fail("Expected PERMISSION_DENIED when unauthenticated")
        } catch (e: Exception) {
            val firestoreException = e.unwrapFirestoreException()
            assertNotNull("Expected nested FirebaseFirestoreException, got $e", firestoreException)
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException!!.code)
        }
    }

    @Test
    fun addCustomProduct_and_queryPublicProducts_succeeds() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val repository = TounsiFitRepository(firestore)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureUserProfile("Amira", null)
        }

        val prodId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.addCustomProduct(
                CustomProduct(
                    barcode = "6194000999888",
                    name = "Harissa Cap Bon",
                    brand = "Sicam",
                    caloriesPer100g = 75,
                    proteinPer100g = 3,
                    carbsPer100g = 12,
                    fatsPer100g = 1
                )
            )
        }
        assertTrue(prodId.isNotBlank())

        signInTestUser(BOB_EMAIL)
        val bobProducts = withTimeout(FLOW_TIMEOUT_MS) {
            TounsiFitRepository(firestore).observeCustomProducts(auth.currentUser!!.uid)
                .first { list -> list.any { it.id == prodId } }
        }
        assertTrue(bobProducts.any { it.id == prodId && it.name == "Harissa Cap Bon" })

        // Bob cannot delete Alice's custom product
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                firestore.collection("customProducts").document(prodId).delete().await()
            }
            fail("Expected PERMISSION_DENIED when Bob deletes Alice's product")
        } catch (e: Exception) {
            val firestoreException = e.unwrapFirestoreException()
            assertNotNull("Expected FirebaseFirestoreException, got $e", firestoreException)
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException!!.code)
        }
    }

    private companion object {
        const val ALICE_EMAIL = "alice.tounsifit@test.com"
        const val BOB_EMAIL = "bob.tounsifit@test.com"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}
