package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.MealType
import com.example.data.model.RecipeGoal
import com.example.data.model.TounsiFitCatalog
import com.example.data.model.TounsiRecipe
import com.example.ui.components.BrutalistActionButton
import com.example.ui.components.BrutalistCard
import com.example.ui.components.SectionMonoHeader
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.ui.theme.SpaceMonoFamily
import com.example.ui.theme.TounsiFitColors

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RecipesAndFridgeSection(
    language: AppLanguage,
    onLogRecipe: (TounsiRecipe, MealType) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    var selectedGoal by remember { mutableStateOf(RecipeGoal.ALL) }
    var selectedIngredientIds by remember { mutableStateOf(setOf<String>()) }
    var recipeToLog by remember { mutableStateOf<TounsiRecipe?>(null) }

    val rankedRecipes = remember(selectedGoal, selectedIngredientIds) {
        TounsiFitCatalog.recipes
            .filter { selectedGoal == RecipeGoal.ALL || it.goal == selectedGoal }
            .map { recipe ->
                val missing = if (selectedIngredientIds.isEmpty()) {
                    0
                } else {
                    recipe.ingredientIds.count { it !in selectedIngredientIds }
                }
                recipe to missing
            }
            .sortedWith(
                compareBy<Pair<TounsiRecipe, Int>> { it.second }
                    .thenBy { it.first.prepMinutes }
            )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Canary Yellow Index Banner matching tounsifit.me Food Index section
        BrutalistCard(
            containerColor = TounsiFitColors.CanaryYellow,
            borderColor = TounsiFitColors.PitchBlack,
            shadowColor = tokens.hardShadow,
            cornerRadius = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionMonoHeader(
                    leftTag = strings.foodIndexTag,
                    rightTag = "TN INDEX",
                    tint = TounsiFitColors.PitchBlack
                )
                Text(
                    text = strings.foodIndexHeadline,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TounsiFitColors.PitchBlack
                )
                Text(
                    text = strings.foodIndexSub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TounsiFitColors.PitchBlack
                )
            }
        }

        // Fridge Selector Card
        BrutalistCard(
            containerColor = tokens.cardSurface,
            cornerRadius = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.whatCanICookTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = ArchivoBlackFamily,
                            color = tokens.inkPrimary
                        )
                        Text(
                            text = strings.whatCanICookSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.inkMuted
                        )
                    }
                    if (selectedIngredientIds.isNotEmpty()) {
                        TextButton(onClick = { selectedIngredientIds = emptySet() }) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.clearSelection, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TounsiFitCatalog.fridgeIngredients.forEach { ing ->
                        val isSelected = ing.id in selectedIngredientIds
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) tokens.yellowAccent else tokens.cardSurfaceAlt)
                                .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                                .clickable {
                                    selectedIngredientIds = if (isSelected) {
                                        selectedIngredientIds - ing.id
                                    } else {
                                        selectedIngredientIds + ing.id
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("fridge_chip_${ing.id}")
                        ) {
                            Text(
                                text = ing.localizedLabel(language).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) tokens.onYellowAccent else tokens.inkPrimary
                            )
                        }
                    }
                }
            }
        }

        // Goal filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RecipeGoal.entries.forEach { goal ->
                val label = when (goal) {
                    RecipeGoal.ALL -> strings.goalAll
                    RecipeGoal.CUT -> strings.goalCut
                    RecipeGoal.MAINTAIN -> strings.goalMaintain
                    RecipeGoal.BULK -> strings.goalBulk
                }
                val selected = selectedGoal == goal
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (selected) tokens.cobaltAccent else tokens.cardSurface)
                        .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                        .clickable { selectedGoal = goal }
                        .padding(vertical = 10.dp)
                        .testTag("recipe_goal_${goal.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color.White else tokens.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        rankedRecipes.forEachIndexed { index, (recipe, missingCount) ->
            TounsiRecipeCard(
                plateIndex = index + 1,
                recipe = recipe,
                language = language,
                hasIngredientFilter = selectedIngredientIds.isNotEmpty(),
                missingCount = missingCount,
                onLogWithAddons = { adjustedRecipe -> recipeToLog = adjustedRecipe }
            )
        }

        Text(
            text = strings.foodIndexFootnote,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.inkMuted,
            modifier = Modifier.padding(top = 4.dp)
        )
    }

    val pendingRecipe = recipeToLog
    if (pendingRecipe != null) {
        ModalBottomSheet(
            onDismissRequest = { recipeToLog = null },
            containerColor = tokens.cardSurface,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            var chosenSlot by remember { mutableStateOf(MealType.LUNCH) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = pendingRecipe.localizedTitle(language).uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = tokens.inkPrimary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(tokens.yellowAccent)
                        .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${pendingRecipe.calories} KCAL • P ${pendingRecipe.proteinG}G • C ${pendingRecipe.carbsG}G • F ${pendingRecipe.fatsG}G",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.onYellowAccent
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealType.entries.forEach { slot ->
                        val slotLabel = when (slot) {
                            MealType.BREAKFAST -> strings.breakfast
                            MealType.LUNCH -> strings.lunch
                            MealType.DINNER -> strings.dinner
                            MealType.SNACK -> strings.snack
                        }
                        FilterChip(
                            selected = chosenSlot == slot,
                            onClick = { chosenSlot = slot },
                            label = { Text(slotLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tokens.yellowAccent,
                                selectedLabelColor = tokens.onYellowAccent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                BrutalistActionButton(
                    text = strings.logRecipeButton,
                    onClick = {
                        onLogRecipe(pendingRecipe, chosenSlot)
                        recipeToLog = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_log_recipe_button")
                )
            }
        }
    }
}

@Composable
private fun TounsiRecipeCard(
    plateIndex: Int,
    recipe: TounsiRecipe,
    language: AppLanguage,
    hasIngredientFilter: Boolean,
    missingCount: Int,
    onLogWithAddons: (TounsiRecipe) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    var expanded by remember(recipe.id) { mutableStateOf(false) }
    var withKhobz by remember(recipe.id) { mutableStateOf(false) }
    var withZitHarissa by remember(recipe.id) { mutableStateOf(false) }

    val extraKcal = (if (withKhobz) 190 else 0) + (if (withZitHarissa) 110 else 0)
    val extraCarbs = if (withKhobz) 36 else 0
    val extraProtein = if (withKhobz) 5 else 0
    val extraFats = (if (withKhobz) 2 else 0) + (if (withZitHarissa) 12 else 0)

    val displayedKcal = recipe.calories + extraKcal
    val displayedProtein = recipe.proteinG + extraProtein
    val displayedCarbs = recipe.carbsG + extraCarbs
    val displayedFats = recipe.fatsG + extraFats

    val plateTag = String.format(java.util.Locale.US, "PLATE / %02d", plateIndex)
    val bannerColor = when (plateIndex % 3) {
        1 -> TounsiFitColors.CanaryYellow
        2 -> TounsiFitColors.CobaltElectric
        else -> TounsiFitColors.TunisianRedBright
    }
    val dishEmoji = when {
        recipe.id.contains("brik", ignoreCase = true) || recipe.id.contains("brick", ignoreCase = true) -> "🥟"
        recipe.id.contains("couscous", ignoreCase = true) || recipe.id.contains("dorade", ignoreCase = true) -> "🍛"
        recipe.id.contains("ojja", ignoreCase = true) -> "🍳"
        recipe.id.contains("lablabi", ignoreCase = true) -> "🍲"
        recipe.id.contains("oats", ignoreCase = true) -> "🔥"
        else -> "🥘"
    }

    BrutalistCard(
        onClick = { expanded = !expanded },
        containerColor = tokens.cardSurface,
        cornerRadius = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Plate Visual Header matching screenshots 127 & 128
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .background(bannerColor)
        ) {
            if (recipe.imageRes != null) {
                Image(
                    painter = painterResource(id = recipe.imageRes),
                    contentDescription = recipe.localizedTitle(language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dishEmoji,
                        style = MaterialTheme.typography.displayLarge
                    )
                }
            }

            // PLATE / XX tag
            Surface(
                color = TounsiFitColors.PitchBlack,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = plateTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = TounsiFitColors.CanaryYellow,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // "+" button smoothly rotates into "×" when expanded
            val iconRotation by animateFloatAsState(
                targetValue = if (expanded) 45f else 0f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
                label = "recipe_expand_rot"
            )
            Surface(
                onClick = { expanded = !expanded },
                shape = CircleShape,
                color = TounsiFitColors.CrispWhite,
                shadowElevation = 3.dp,
                border = BorderStroke(1.25.dp, TounsiFitColors.PitchBlack.copy(alpha = 0.25f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = TounsiFitColors.PitchBlack,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = iconRotation }
                    )
                }
            }
        }

        HorizontalDivider(color = tokens.border, thickness = 2.dp)

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = recipe.localizedTitle(language),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = ArchivoBlackFamily,
                color = tokens.inkPrimary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(TounsiFitColors.CanaryYellow)
                        .border(1.5.dp, TounsiFitColors.PitchBlack, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$displayedKcal kcal",
                        style = MaterialTheme.typography.labelSmall,
                        color = TounsiFitColors.PitchBlack
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(tokens.cardSurfaceAlt)
                        .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${displayedProtein}g Protein",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.inkPrimary
                    )
                }
                Text(
                    text = String.format(strings.prepMinutesUnit, recipe.prepMinutes),
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.inkMuted
                )
            }

            if (hasIngredientFilter) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (missingCount == 0) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = tokens.cobaltAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.readyToCookBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.cobaltAccent
                        )
                    } else {
                        Text(
                            text = String.format(strings.missingIngredientsCount, missingCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.redAccent
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                exit = shrinkVertically(spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)) + fadeOut(tween(140))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = tokens.border, thickness = 1.dp)
                    Text(
                        text = recipe.localizedSummary(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.inkMuted
                    )

                    // Expanded macro pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MacroMiniBox("KCAL", "$displayedKcal", Modifier.weight(1f))
                        MacroMiniBox("PRO", "${displayedProtein}g", Modifier.weight(1f))
                        MacroMiniBox("CARB", "${displayedCarbs}g", Modifier.weight(1f))
                        MacroMiniBox("FAT", "${displayedFats}g", Modifier.weight(1f))
                    }

                    // Interactive Tunisian add-on toggles matching prompt
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AddOnToggleChip(
                            label = strings.addOnKhobz,
                            checked = withKhobz,
                            onToggle = { withKhobz = !withKhobz }
                        )
                        AddOnToggleChip(
                            label = strings.addOnZitHarissa,
                            checked = withZitHarissa,
                            onToggle = { withZitHarissa = !withZitHarissa }
                        )
                    }
                }
            }

            BrutalistActionButton(
                text = strings.logRecipeButton,
                containerColor = tokens.yellowAccent,
                contentColor = tokens.onYellowAccent,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                onClick = {
                    val adjusted = recipe.copy(
                        calories = displayedKcal,
                        proteinG = displayedProtein,
                        carbsG = displayedCarbs,
                        fatsG = displayedFats
                    )
                    onLogWithAddons(adjusted)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("log_recipe_${recipe.id}")
            )
        }
    }
}

@Composable
private fun MacroMiniBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTounsiBrutalistColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(tokens.cardSurfaceAlt)
            .border(1.dp, tokens.border, RoundedCornerShape(4.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = SpaceMonoFamily,
            color = tokens.inkMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = tokens.inkPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AddOnToggleChip(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val tokens = LocalTounsiBrutalistColors.current
    val haptic = LocalHapticFeedback.current
    val bg by animateColorAsState(
        targetValue = if (checked) tokens.cobaltAccent else tokens.cardSurfaceAlt,
        animationSpec = tween(180),
        label = "addon_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (checked) Color.White else tokens.inkPrimary,
        animationSpec = tween(180),
        label = "addon_fg"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.25.dp, tokens.border.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggle()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg
        )
        Text(
            text = if (checked) "ON ✓" else "ADD +",
            style = MaterialTheme.typography.labelSmall,
            color = if (checked) TounsiFitColors.CanaryYellow else tokens.inkMuted
        )
    }
}
