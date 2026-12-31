package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.DailyStats
import com.example.data.model.MealLog
import com.example.data.model.UserProfile
import com.example.ui.components.BrutalistActionButton
import com.example.ui.components.BrutalistCard
import com.example.ui.components.BrutalistPillBadge
import com.example.ui.components.CalorieRingProgress
import com.example.ui.components.MacroProgressRow
import com.example.ui.components.MarqueeTickerBar
import com.example.ui.components.SectionMonoHeader
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.ui.theme.TounsiFitColors
import com.example.util.DateUtil
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    profile: UserProfile,
    todayStats: DailyStats,
    recentMeals: List<MealLog>,
    language: AppLanguage,
    hasStepSensor: Boolean,
    hasStepPermission: Boolean,
    onOpenProfile: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenMeals: () -> Unit,
    onOpenWhatCanICook: () -> Unit,
    onOpenWater: () -> Unit,
    onRequestStepPermission: () -> Unit,
    onAddManualSteps: (Int) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val locale = when (language) {
        AppLanguage.FR -> Locale.FRENCH
        AppLanguage.AR -> Locale("ar")
        AppLanguage.EN -> Locale.ENGLISH
    }
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> strings.goodMorning
        hour < 18 -> strings.goodAfternoon
        else -> strings.goodEvening
    }

    val proteinTarget = ((profile.calorieGoal * 0.30) / 4.0).toInt().coerceAtLeast(60)
    val carbsTarget = ((profile.calorieGoal * 0.40) / 4.0).toInt().coerceAtLeast(100)
    val fatsTarget = ((profile.calorieGoal * 0.30) / 9.0).toInt().coerceAtLeast(40)

    val deduplicatedRecent = recentMeals.distinctBy { "${it.name}|${it.brand}|${it.dateKey}|${it.mealType}" }.take(5)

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BrutalistPillBadge(
                            text = strings.builtDifferentBadge,
                            containerColor = tokens.yellowAccent,
                            contentColor = tokens.onYellowAccent,
                            dotColor = tokens.redAccent
                        )
                        Text(
                            text = "36°48' N / 10°11' E",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.inkMuted
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.cobaltAccent
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = profile.displayName.ifBlank { strings.appName }.uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = tokens.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = DateUtil.fullDateDisplay(locale).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.inkMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        UserAvatarBadge(
                            displayName = profile.displayName,
                            photoUrl = profile.photoUrl,
                            onClick = onOpenProfile
                        )
                    }
                }
            }

            item {
                SectionMonoHeader(
                    leftTag = "01 / CALORIE RADAR",
                    rightTag = "BEL TOUNSI"
                )
                Spacer(modifier = Modifier.height(6.dp))
                BrutalistCard(
                    containerColor = tokens.cardSurface,
                    cornerRadius = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CalorieRingProgress(
                            caloriesIn = todayStats.caloriesIn,
                            calorieGoal = profile.calorieGoal,
                            remainingLabel = strings.remaining,
                            overGoalLabel = strings.overGoal
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        MacroProgressRow(
                            icon = Icons.Rounded.Bolt,
                            label = strings.protein,
                            currentG = todayStats.proteinG,
                            targetG = proteinTarget,
                            accentColor = tokens.redAccent
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        MacroProgressRow(
                            icon = Icons.Rounded.Grain,
                            label = strings.carbs,
                            currentG = todayStats.carbsG,
                            targetG = carbsTarget,
                            accentColor = tokens.cobaltAccent
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        MacroProgressRow(
                            icon = Icons.Rounded.LocalFireDepartment,
                            label = strings.fats,
                            currentG = todayStats.fatsG,
                            targetG = fatsTarget,
                            accentColor = tokens.yellowAccent
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BrutalistCard(
                        onClick = onOpenWater,
                        containerColor = tokens.cardSurface,
                        shadowColor = tokens.cobaltAccent,
                        cornerRadius = 8.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_water_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(tokens.cobaltAccent)
                                    .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = strings.water,
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = String.format(Locale.US, "%.1fL", todayStats.waterMl / 1000f),
                                style = MaterialTheme.typography.headlineSmall,
                                color = tokens.inkPrimary
                            )
                            Text(
                                text = "💧 ${strings.water} / ${profile.waterGoalMl / 1000f}L",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    BrutalistCard(
                        onClick = {
                            if (hasStepSensor && !hasStepPermission) {
                                onRequestStepPermission()
                            } else if (!hasStepSensor) {
                                onAddManualSteps(1000)
                            }
                        },
                        containerColor = tokens.cardSurface,
                        shadowColor = tokens.redAccent,
                        cornerRadius = 8.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_steps_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(tokens.yellowAccent)
                                    .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsWalk,
                                    contentDescription = strings.steps,
                                    tint = tokens.onYellowAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = todayStats.steps.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = tokens.inkPrimary
                            )
                            Text(
                                text = when {
                                    hasStepSensor && !hasStepPermission -> strings.enableStepsAction
                                    hasStepSensor -> "🔥 ${strings.steps}"
                                    else -> "🔥 ${strings.steps} (+1K)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasStepSensor && !hasStepPermission) {
                                    tokens.redAccent
                                } else {
                                    tokens.inkMuted
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            item {
                SectionMonoHeader(leftTag = strings.quickActions)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BrutalistActionButton(
                        text = strings.scannerAction,
                        containerColor = tokens.yellowAccent,
                        contentColor = tokens.onYellowAccent,
                        onClick = onOpenScanner,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_scanner_button")
                    )
                    BrutalistActionButton(
                        text = strings.addMealAction,
                        containerColor = tokens.cardSurface,
                        contentColor = tokens.inkPrimary,
                        onClick = onOpenMeals,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_add_meal_button")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                BrutalistCard(
                    onClick = onOpenWhatCanICook,
                    containerColor = tokens.cardSurface,
                    cornerRadius = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_what_can_i_cook_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(tokens.yellowAccent)
                                .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🍲", style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.whatCanICookTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = ArchivoBlackFamily,
                                color = tokens.inkPrimary
                            )
                            Text(
                                text = strings.whatCanICookSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = tokens.inkPrimary
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.recentScans,
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.inkPrimary
                    )
                    TextButton(onClick = onOpenMeals) {
                        Text(
                            text = strings.viewAll,
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.cobaltAccent
                        )
                    }
                }
            }

            if (deduplicatedRecent.isEmpty()) {
                item {
                    BrutalistCard(
                        containerColor = tokens.cardSurface,
                        cornerRadius = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Restaurant,
                                contentDescription = null,
                                tint = tokens.redAccent
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = strings.noRecentMeals,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.inkMuted
                            )
                        }
                    }
                }
            } else {
                items(deduplicatedRecent, key = { it.id.ifBlank { "${it.name}_${it.dateKey}_${it.mealType}" } }) { meal ->
                    RecentMealRowCard(meal = meal, onClick = onOpenMeals)
                }
            }

            item {
                BrutalistCard(
                    onClick = onOpenScanner,
                    containerColor = tokens.cobaltAccent,
                    borderColor = tokens.border,
                    shadowColor = tokens.yellowAccent,
                    cornerRadius = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_ai_scanner_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionMonoHeader(
                            leftTag = "04 / AI PLATE VISION",
                            rightTag = "BEL TOUNSI",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = strings.mediterraneanTipTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TounsiFitColors.CanaryYellow
                        )
                        Text(
                            text = strings.mediterraneanTipBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Surface(
                            color = TounsiFitColors.CanaryYellow,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.5.dp, TounsiFitColors.PitchBlack)
                        ) {
                            Text(
                                text = "${strings.tapToScan} ↗",
                                style = MaterialTheme.typography.labelMedium,
                                color = TounsiFitColors.PitchBlack,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                MarqueeTickerBar()
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun RecentMealRowCard(
    meal: MealLog,
    onClick: () -> Unit
) {
    val tokens = LocalTounsiBrutalistColors.current
    val lower = meal.name.lowercase()
    val thumbRes = when {
        "poisson" in lower || "fish" in lower -> R.drawable.img_food_couscous_poisson
        "lamb" in lower || "agneau" in lower || "علوش" in lower -> R.drawable.img_food_couscous_lamb
        "couscous" in lower || "كسكسي" in lower -> R.drawable.img_food_couscous
        "lablabi" in lower && ("kaskrout" in lower || "casse" in lower || "كسكروت" in lower) -> R.drawable.img_food_kaskrout_lablabi
        "lablabi" in lower || "لبلابي" in lower -> R.drawable.img_food_lablabi
        "brik" in lower || "brick" in lower || "بريك" in lower -> R.drawable.img_food_brik_oeuf
        "ojja" in lower || "عجة" in lower -> R.drawable.img_food_ojja
        "tajine" in lower || "طاجين" in lower -> R.drawable.img_food_tajine_maadnous
        "chorba" in lower || "شربة" in lower -> R.drawable.img_food_chorba_frik
        "mloukhia" in lower || "ملوخية" in lower -> R.drawable.img_food_mloukhia
        "fricas" in lower || "فريكاسي" in lower -> R.drawable.img_food_fricasse
        "chapati" in lower || "شباتي" in lower -> R.drawable.img_food_chapati_mahdia
        "makloub" in lower || "مقلوب" in lower -> R.drawable.img_food_makloub
        "malfouf" in lower || "ملفوف" in lower -> R.drawable.img_food_malfouf
        "kaskrout" in lower || "casse-cro" in lower || "كسكروت" in lower -> R.drawable.img_food_kaskrout_tunisien
        "dorade" in lower || "sea bream" in lower -> R.drawable.img_food_dorade
        "oat" in lower || "avoine" in lower || "شوفان" in lower -> R.drawable.img_food_oats_dates
        "chickpea" in lower && "chicken" in lower -> R.drawable.img_food_chicken_chickpeas
        "yogurt" in lower || "yaourt" in lower || "vitalait" in lower -> R.drawable.img_food_vitalait_nature
        "milk" in lower || "lait" in lower || "délice" in lower || "delice" in lower -> R.drawable.img_food_delice_lait
        "sardine" in lower || "سردينة" in lower -> R.drawable.img_food_sardines
        "tomato paste" in lower || "concentré" in lower || "sicam" in lower -> R.drawable.img_food_sicam_tomate
        "date" in lower || "datte" in lower || "تمر" in lower -> R.drawable.img_food_deglet_nour
        "tuna" in lower || "thon" in lower || "manar" in lower -> R.drawable.img_food_el_manar_thon
        else -> R.drawable.img_food_slata_mechouia
    }
    BrutalistCard(
        onClick = onClick,
        containerColor = tokens.cardSurface,
        cornerRadius = 6.dp,
        shadowOffset = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = thumbRes),
                contentDescription = meal.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meal.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = ArchivoBlackFamily,
                    color = tokens.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(meal.brand, "${meal.servingGrams}g").filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkMuted,
                    maxLines = 1
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(tokens.yellowAccent)
                        .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${meal.calories} KCAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onYellowAccent
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "P:${meal.proteinG}G C:${meal.carbsG}G",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.inkMuted
                )
            }
        }
    }
}
