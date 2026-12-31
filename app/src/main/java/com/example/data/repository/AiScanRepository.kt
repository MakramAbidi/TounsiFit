package com.example.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AiNutritionEstimate
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class AiScanRepository {

    private val nutritionSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Dish or packaged food name (e.g. Tunisian Fish Couscous, Sicam Tuna)"),
            "brandOrOrigin" to Schema.string(description = "Brand name if visible on label, or Homemade / Tunisian Cuisine"),
            "servingGrams" to Schema.integer(description = "Estimated serving weight in grams"),
            "calories" to Schema.integer(description = "Estimated total calories in kcal for the serving"),
            "proteinG" to Schema.integer(description = "Estimated protein in grams"),
            "carbsG" to Schema.integer(description = "Estimated carbohydrates in grams"),
            "fatsG" to Schema.integer(description = "Estimated fats in grams"),
            "detectedKind" to Schema.enumeration(
                values = listOf("DISH", "NUTRITION_LABEL", "PACKAGED_PRODUCT"),
                description = "Whether the image shows a prepared dish, nutrition facts table, or packaged item"
            ),
            "confidence" to Schema.enumeration(
                values = listOf("HIGH", "MEDIUM", "LOW"),
                description = "Confidence level of dish/label identification and macro estimate"
            ),
            "notes" to Schema.string(description = "Brief 1-sentence nutrition summary")
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = nutritionSchema
            }
        )
    }

    suspend fun analyzeFoodImage(bitmap: Bitmap, hint: String = ""): Result<AiNutritionEstimate> {
        return try {
            val scaled = downscaleForInlineUpload(bitmap)
            val promptText = buildString {
                append("Analyze this food photo or nutrition facts label for a Tunisian nutrition tracker (TounsiFit). ")
                append("If it is a nutrition facts table, read the exact kcal, protein, carbs, and fat values. ")
                append("If it is a dish (such as Couscous, Brik, Lablabi, Ojja, Slata Mechouia, Makloub, grilled fish, salad, etc.), ")
                append("identify the dish and estimate a realistic portion size in grams and macronutrients. ")
                if (hint.isNotBlank()) {
                    append("User hint: ").append(hint.trim()).append(". ")
                }
            }

            val response = withTimeout(60_000L) {
                model.generateContent(
                    content {
                        image(scaled)
                        text(promptText)
                    }
                )
            }

            val jsonText = response.text
                ?: return Result.failure(IllegalStateException("AI returned an empty response."))

            val json = JSONObject(jsonText)
            Result.success(
                AiNutritionEstimate(
                    name = json.optString("name", "Analyzed Meal").ifBlank { "Analyzed Meal" },
                    brandOrOrigin = json.optString("brandOrOrigin", "Homemade"),
                    servingGrams = json.optInt("servingGrams", 200).coerceIn(1, 5000),
                    calories = json.optInt("calories", 250).coerceIn(0, 10000),
                    proteinG = json.optInt("proteinG", 12).coerceIn(0, 1000),
                    carbsG = json.optInt("carbsG", 25).coerceIn(0, 1000),
                    fatsG = json.optInt("fatsG", 8).coerceIn(0, 1000),
                    detectedKind = json.optString("detectedKind", "DISH"),
                    confidence = json.optString("confidence", "MEDIUM").uppercase(),
                    notes = json.optString("notes", "")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI food analysis timed out", e)
            Result.failure(IllegalStateException("Food analysis timed out after 60 seconds. Please try again.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI food analysis failed", e)
            Result.failure(e)
        }
    }

    private fun downscaleForInlineUpload(bitmap: Bitmap, maxDimension: Int = 1280): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap
        val ratio = minOf(maxDimension.toFloat() / width, maxDimension.toFloat() / height)
        val targetW = (width * ratio).toInt().coerceAtLeast(1)
        val targetH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private companion object {
        const val TAG = "AiScanRepository"
    }
}
