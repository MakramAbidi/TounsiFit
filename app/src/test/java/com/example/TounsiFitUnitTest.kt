package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.TounsiFitCatalog
import com.example.data.model.UserProfile
import com.example.util.DateUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class TounsiFitUnitTest {

    @Test
    fun appLanguage_toLocale_returnsExpectedLanguageTags() {
        assertEquals(Locale.ENGLISH, AppLanguage.EN.toLocale())
        assertEquals(Locale.FRENCH, AppLanguage.FR.toLocale())
        assertEquals("ar", AppLanguage.AR.toLocale().language)
    }

    @Test
    fun userProfile_bmiAndLevel_computeCorrectly() {
        val profile = UserProfile(heightCm = 180, weightKg = 81.0, xp = 500)
        assertEquals(25.0, profile.bmi, 0.001)
        assertEquals(3, profile.level)

        val zeroHeight = UserProfile(heightCm = 0, weightKg = 70.0, xp = 249)
        assertEquals(0.0, zeroHeight.bmi, 0.0)
        assertEquals(1, zeroHeight.level)
        assertEquals(2, UserProfile(xp = 250).level)
    }

    @Test
    fun catalog_hasUniqueIdsAndValidIntegrity() {
        val foodIds = TounsiFitCatalog.foods.map { it.id }
        assertEquals("Duplicate food IDs found", foodIds.size, foodIds.toSet().size)

        val nonEmptyBarcodes = TounsiFitCatalog.foods.map { it.barcode }.filter { it.isNotBlank() }
        assertEquals("Duplicate food barcodes found", nonEmptyBarcodes.size, nonEmptyBarcodes.toSet().size)

        TounsiFitCatalog.foods.forEach { item ->
            assertTrue("Food ${item.id} has blank EN name", item.localizedName(AppLanguage.EN).isNotBlank())
            assertTrue("Food ${item.id} has blank FR name", item.localizedName(AppLanguage.FR).isNotBlank())
            assertTrue("Food ${item.id} has blank AR name", item.localizedName(AppLanguage.AR).isNotBlank())
            assertTrue("Food ${item.id} has non-positive serving", item.defaultServingGrams > 0)
            assertTrue("Food ${item.id} has negative calories", item.caloriesPer100g >= 0)
        }

        val challengeIds = TounsiFitCatalog.challenges.map { it.id }
        assertEquals("Duplicate challenge IDs found", challengeIds.size, challengeIds.toSet().size)

        val ingredientIds = TounsiFitCatalog.fridgeIngredients.map { it.id }.toSet()
        assertEquals(
            "Duplicate fridge ingredient IDs found",
            TounsiFitCatalog.fridgeIngredients.size,
            ingredientIds.size
        )

        val recipeIds = TounsiFitCatalog.recipes.map { it.id }
        assertEquals("Duplicate recipe IDs found", recipeIds.size, recipeIds.toSet().size)
        TounsiFitCatalog.recipes.forEach { recipe ->
            assertTrue("Recipe ${recipe.id} has blank EN title", recipe.localizedTitle(AppLanguage.EN).isNotBlank())
            assertTrue("Recipe ${recipe.id} has blank FR title", recipe.localizedTitle(AppLanguage.FR).isNotBlank())
            assertTrue("Recipe ${recipe.id} has blank AR title", recipe.localizedTitle(AppLanguage.AR).isNotBlank())
            val unknownIngredients = recipe.ingredientIds.filterNot { it in ingredientIds }
            assertTrue(
                "Recipe ${recipe.id} references unknown ingredients: $unknownIngredients",
                unknownIngredients.isEmpty()
            )
        }
    }

    @Test
    fun catalog_findByBarcode_handlesWhitespaceAndMissing() {
        val sample = TounsiFitCatalog.foods.first { it.barcode.isNotBlank() }
        assertEquals(sample.id, TounsiFitCatalog.findByBarcode(sample.barcode)?.id)
        assertEquals(sample.id, TounsiFitCatalog.findByBarcode("  ${sample.barcode}  ")?.id)
        assertNull(TounsiFitCatalog.findByBarcode("   "))
        assertNull(TounsiFitCatalog.findByBarcode("0000000000000"))
        assertNotNull(TounsiFitCatalog.findByBarcode("6194000100451"))
    }

    @Test
    fun dateUtil_shiftAndHeaders_workCorrectly() {
        assertEquals("2026-01-01", DateUtil.shiftDateKey("2025-12-31", 1))
        assertEquals("2025-12-31", DateUtil.shiftDateKey("2026-01-01", -1))

        val last7 = DateUtil.last7DateKeys()
        assertEquals(7, last7.size)
        assertEquals(DateUtil.todayDateKey(), last7.last())
        assertEquals(DateUtil.shiftDateKey(DateUtil.todayDateKey(), -6), last7.first())

        val today = DateUtil.todayDateKey()
        val yesterday = DateUtil.shiftDateKey(today, -1)
        assertEquals("Today", DateUtil.formattedDateHeader(today, "Today", "Yesterday", Locale.ENGLISH))
        assertEquals("Yesterday", DateUtil.formattedDateHeader(yesterday, "Today", "Yesterday", Locale.ENGLISH))
    }
}
