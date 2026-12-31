package com.example.data.model

import androidx.annotation.DrawableRes
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class MealType {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK
}

enum class MealSource {
    CATALOG,
    AI_SCAN,
    BARCODE,
    CUSTOM
}

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    FR("fr", "Français"),
    AR("ar", "العربية");

    fun toLocale(): Locale = when (this) {
        EN -> Locale.ENGLISH
        FR -> Locale.FRENCH
        AR -> Locale.forLanguageTag("ar")
    }
}

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val heightCm: Int = 175,
    val weightKg: Double = 72.0,
    val age: Int = 28,
    val calorieGoal: Int = 2200,
    val waterGoalMl: Int = 2500,
    val stepGoal: Int = 10000,
    val xp: Int = 0,
    val streakDays: Int = 1,
    val reminderIntervalHours: Int = 2,
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val bmi: Double
        get() {
            val meters = heightCm / 100.0
            return if (meters > 0.0) weightKg / (meters * meters) else 0.0
        }

    val level: Int
        get() = (xp / 250) + 1
}

@IgnoreExtraProperties
data class MealLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mealType: String = MealType.LUNCH.name,
    val name: String = "",
    val brand: String = "",
    val barcode: String = "",
    val servingGrams: Int = 100,
    val calories: Int = 0,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatsG: Int = 0,
    val source: String = MealSource.CATALOG.name,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class DailyStats(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val waterMl: Int = 0,
    val steps: Int = 0,
    val caloriesIn: Int = 0,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatsG: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class ChallengeProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val challengeId: String = "",
    val joined: Boolean = false,
    val progressRatio: Double = 0.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class CustomProduct(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val isPublic: Boolean = true,
    val barcode: String = "",
    val name: String = "",
    val brand: String = "",
    val caloriesPer100g: Int = 0,
    val proteinPer100g: Int = 0,
    val carbsPer100g: Int = 0,
    val fatsPer100g: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val isPublic: Boolean = true,
    val displayName: String = "",
    val level: Int = 1,
    val xp: Int = 0,
    val streakDays: Int = 1,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class FoodCatalogItem(
    val id: String,
    val nameEn: String,
    val nameFr: String,
    val nameAr: String,
    val brand: String,
    val barcode: String,
    val defaultServingGrams: Int,
    val caloriesPer100g: Int,
    val proteinPer100g: Int,
    val carbsPer100g: Int,
    val fatsPer100g: Int,
    val category: String,
    @param:DrawableRes val imageRes: Int? = null
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> nameEn
        AppLanguage.FR -> nameFr
        AppLanguage.AR -> nameAr
    }
}

data class ChallengeDefinition(
    val id: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val descEn: String,
    val descFr: String,
    val descAr: String,
    val durationDays: Int,
    val iconKey: String,
    val metricType: String
)

data class AiNutritionEstimate(
    val name: String,
    val brandOrOrigin: String,
    val servingGrams: Int,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int,
    val detectedKind: String,
    val confidence: String = "MEDIUM",
    val notes: String
)

enum class RecipeGoal {
    ALL,
    CUT,
    MAINTAIN,
    BULK
}

data class FridgeIngredient(
    val id: String,
    val labelEn: String,
    val labelFr: String,
    val labelAr: String
) {
    fun localizedLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> labelEn
        AppLanguage.FR -> labelFr
        AppLanguage.AR -> labelAr
    }
}

data class TounsiRecipe(
    val id: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val summaryEn: String,
    val summaryFr: String,
    val summaryAr: String,
    val prepMinutes: Int,
    val goal: RecipeGoal,
    val servingGrams: Int,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int,
    val ingredientIds: List<String>,
    val sourceCredit: String,
    @param:DrawableRes val imageRes: Int? = null
) {
    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> titleEn
        AppLanguage.FR -> titleFr
        AppLanguage.AR -> titleAr
    }

    fun localizedSummary(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> summaryEn
        AppLanguage.FR -> summaryFr
        AppLanguage.AR -> summaryAr
    }
}
