package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CustomProduct
import com.example.data.model.FoodCatalogItem
import com.example.data.model.MealLog
import com.example.data.model.MealType
import com.example.data.model.TounsiFitCatalog
import com.example.data.model.TounsiRecipe
import com.example.ui.components.BrutalistActionButton
import com.example.ui.components.BrutalistCard
import com.example.ui.components.SectionMonoHeader
import com.example.ui.components.SlidingSegmentedControl
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.ui.theme.TounsiFitColors
import com.example.ui.viewmodel.UiState
import com.example.util.DateUtil
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealsScreen(
    selectedDateKey: String,
    mealsState: UiState<List<MealLog>>,
    calorieGoal: Int,
    language: AppLanguage,
    customProducts: List<CustomProduct>,
    initialTab: Int = 0,
    onConsumeInitialTab: () -> Unit = {},
    onBack: () -> Unit,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onOpenScanner: () -> Unit,
    onLogCatalogFood: (FoodCatalogItem, Int, MealType) -> Unit,
    onLogRecipe: (TounsiRecipe, MealType) -> Unit,
    onLogCustomProduct: (CustomProduct, Int, MealType) -> Unit,
    onCreateCustomFoodAndLog: (String, String, Int, Int, Int, Int, Int, MealType) -> Unit,
    onDeleteMeal: (MealLog) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val locale = when (language) {
        AppLanguage.FR -> Locale.FRENCH
        AppLanguage.AR -> Locale("ar")
        AppLanguage.EN -> Locale.ENGLISH
    }
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    LaunchedEffect(initialTab) {
        if (initialTab != 0) {
            selectedTab = initialTab
            onConsumeInitialTab()
        }
    }
    val expandedState = remember {
        mutableStateMapOf(
            MealType.BREAKFAST to true,
            MealType.LUNCH to true,
            MealType.DINNER to true,
            MealType.SNACK to true
        )
    }

    var sheetMealType by remember { mutableStateOf<MealType?>(null) }

    val meals = (mealsState as? UiState.Success)?.data ?: emptyList()
    val totalCalories = meals.sumOf { it.calories }
    val remaining = (calorieGoal - totalCalories).coerceAtLeast(0)
    val progress = if (calorieGoal > 0) (totalCalories.toFloat() / calorieGoal).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "meals_daily_progress"
    )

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.navHome,
                            tint = tokens.inkPrimary
                        )
                    }
                    Text(
                        text = strings.foodLogTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.inkPrimary
                    )
                    Surface(
                        onClick = { sheetMealType = MealType.LUNCH },
                        shape = CircleShape,
                        color = tokens.yellowAccent,
                        contentColor = tokens.onYellowAccent,
                        border = BorderStroke(2.dp, tokens.border),
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("add_meal_fab")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = strings.addMealAction)
                        }
                    }
                }
            }

            item {
                SlidingSegmentedControl(
                    options = listOf(strings.foodLogTab, strings.recipesFridgeTab),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    testTags = listOf("meals_tab_log", "meals_tab_recipes")
                )
            }

            if (selectedTab == 1) {
                item {
                    RecipesAndFridgeSection(
                        language = language,
                        onLogRecipe = { recipe, slot ->
                            onLogRecipe(recipe, slot)
                            selectedTab = 0
                        }
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPrevDay, modifier = Modifier.size(48.dp)) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous",
                                tint = tokens.inkPrimary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(tokens.cardSurface)
                                .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = DateUtil.formattedDateHeader(selectedDateKey, strings.today, strings.yesterday, locale).uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.inkPrimary
                            )
                        }
                        IconButton(
                            onClick = onNextDay,
                            enabled = selectedDateKey < DateUtil.todayDateKey(),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next",
                                tint = if (selectedDateKey < DateUtil.todayDateKey()) tokens.inkPrimary else tokens.inkMuted
                            )
                        }
                    }
                }

                item {
                    BrutalistCard(
                        containerColor = tokens.cardSurface,
                        cornerRadius = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SectionMonoHeader(
                                leftTag = "01 / DAILY BALANCE",
                                rightTag = "$remaining ${strings.remaining}"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = "$totalCalories KCAL",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = tokens.inkPrimary
                                )
                                Text(
                                    text = "${strings.goal}: $calorieGoal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tokens.cobaltAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(tokens.cardSurfaceAlt)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedProgress)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(tokens.yellowAccent)
                                )
                            }
                        }
                    }
                }

                if (mealsState is UiState.Loading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = tokens.cobaltAccent)
                        }
                    }
                } else if (mealsState is UiState.Error) {
                    item {
                        BrutalistCard(
                            containerColor = tokens.redAccent,
                            cornerRadius = 6.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mealsState.message,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(MealType.entries, key = { it.name }) { slot ->
                        val slotMeals = meals.filter { it.mealType == slot.name }
                        val expanded = expandedState[slot] ?: true
                        MealSlotCard(
                            slot = slot,
                            meals = slotMeals,
                            expanded = expanded,
                            onToggleExpand = { expandedState[slot] = !expanded },
                            onAddToSlot = { sheetMealType = slot },
                            onDeleteMeal = onDeleteMeal
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    val activeSlot = sheetMealType
    if (activeSlot != null) {
        ModalBottomSheet(
            onDismissRequest = { sheetMealType = null },
            containerColor = tokens.cardSurface,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            AddFoodSheetContent(
                initialSlot = activeSlot,
                language = language,
                customProducts = customProducts,
                onScanWithCamera = {
                    sheetMealType = null
                    onOpenScanner()
                },
                onSelectCatalog = { item, grams, slot ->
                    onLogCatalogFood(item, grams, slot)
                    sheetMealType = null
                },
                onSelectCustom = { product, grams, slot ->
                    onLogCustomProduct(product, grams, slot)
                    sheetMealType = null
                },
                onCreateCustom = { name, brand, cal, pro, carb, fat, grams, slot ->
                    onCreateCustomFoodAndLog(name, brand, cal, pro, carb, fat, grams, slot)
                    sheetMealType = null
                }
            )
        }
    }
}

@Composable
private fun MealSlotCard(
    slot: MealType,
    meals: List<MealLog>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onAddToSlot: () -> Unit,
    onDeleteMeal: (MealLog) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val (title, emoji, badgeBg) = when (slot) {
        MealType.BREAKFAST -> Triple(strings.breakfast, "🍳", TounsiFitColors.CanaryYellow)
        MealType.LUNCH -> Triple(strings.lunch, "🍛", TounsiFitColors.CobaltElectric)
        MealType.DINNER -> Triple(strings.dinner, "🥘", TounsiFitColors.TunisianRed)
        MealType.SNACK -> Triple(strings.snack, "🥟", TounsiFitColors.CanaryYellow)
    }
    val totalSlotKcal = meals.sumOf { it.calories }

    BrutalistCard(
        containerColor = tokens.cardSurface,
        cornerRadius = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeBg)
                        .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = ArchivoBlackFamily,
                        color = tokens.inkPrimary
                    )
                    Text(
                        text = "$totalSlotKcal KCAL • ${meals.size} ${strings.itemsCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.inkMuted
                    )
                }
                IconButton(onClick = onAddToSlot, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = strings.addToMeal, tint = tokens.cobaltAccent)
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = tokens.inkPrimary
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                exit = shrinkVertically(spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)) + fadeOut(tween(140))
            ) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = tokens.border, thickness = 1.dp)
                    if (meals.isEmpty()) {
                        Text(
                            text = strings.noFoodLogged,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.inkMuted,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        meals.forEach { meal ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = meal.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tokens.inkPrimary
                                    )
                                    Text(
                                        text = "${meal.servingGrams}g • P ${meal.proteinG}g • C ${meal.carbsG}g • F ${meal.fatsG}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.inkMuted
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(tokens.yellowAccent)
                                        .border(1.dp, tokens.border, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${meal.calories} KCAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.onYellowAccent
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteMeal(meal) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = tokens.redAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddFoodSheetContent(
    initialSlot: MealType,
    language: AppLanguage,
    customProducts: List<CustomProduct>,
    onScanWithCamera: () -> Unit,
    onSelectCatalog: (FoodCatalogItem, Int, MealType) -> Unit,
    onSelectCustom: (CustomProduct, Int, MealType) -> Unit,
    onCreateCustom: (String, String, Int, Int, Int, Int, Int, MealType) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    var selectedSlot by remember { mutableStateOf(initialSlot) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateCustom by remember { mutableStateOf(false) }
    var selectedCatalogItem by remember { mutableStateOf<FoodCatalogItem?>(null) }
    var selectedCustomItem by remember { mutableStateOf<CustomProduct?>(null) }
    var servingGrams by remember { mutableIntStateOf(150) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.addMealAction,
                style = MaterialTheme.typography.headlineSmall,
                color = tokens.inkPrimary
            )
            Surface(
                onClick = onScanWithCamera,
                shape = RoundedCornerShape(4.dp),
                color = tokens.yellowAccent,
                border = BorderStroke(1.5.dp, tokens.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        tint = tokens.onYellowAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.scannerAction,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onYellowAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MealType.entries.forEach { slot ->
                val label = when (slot) {
                    MealType.BREAKFAST -> strings.breakfast
                    MealType.LUNCH -> strings.lunch
                    MealType.DINNER -> strings.dinner
                    MealType.SNACK -> strings.snack
                }
                FilterChip(
                    selected = selectedSlot == slot,
                    onClick = { selectedSlot = slot },
                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = tokens.yellowAccent,
                        selectedLabelColor = tokens.onYellowAccent
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedCatalogItem != null || selectedCustomItem != null) {
            val itemName = selectedCatalogItem?.localizedName(language) ?: selectedCustomItem!!.name
            val cal100 = selectedCatalogItem?.caloriesPer100g ?: selectedCustomItem!!.caloriesPer100g
            val pro100 = selectedCatalogItem?.proteinPer100g ?: selectedCustomItem!!.proteinPer100g
            val carb100 = selectedCatalogItem?.carbsPer100g ?: selectedCustomItem!!.carbsPer100g
            val fat100 = selectedCatalogItem?.fatsPer100g ?: selectedCustomItem!!.fatsPer100g
            val factor = servingGrams / 100.0

            BrutalistCard(
                containerColor = tokens.cardSurfaceAlt,
                cornerRadius = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = itemName.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = ArchivoBlackFamily,
                        color = tokens.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${(cal100 * factor).toInt()} KCAL • P ${(pro100 * factor).toInt()}G • C ${(carb100 * factor).toInt()}G • F ${(fat100 * factor).toInt()}G",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.cobaltAccent
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("${strings.servingGrams}: ${servingGrams}G", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = servingGrams.toFloat(),
                        onValueChange = { servingGrams = (it.toInt() / 10 * 10).coerceIn(20, 600) },
                        valueRange = 20f..600f
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(
                            onClick = {
                                selectedCatalogItem = null
                                selectedCustomItem = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.cancel)
                        }
                        BrutalistActionButton(
                            text = strings.addToMeal,
                            onClick = {
                                selectedCatalogItem?.let { onSelectCatalog(it, servingGrams, selectedSlot) }
                                selectedCustomItem?.let { onSelectCustom(it, servingGrams, selectedSlot) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else if (showCreateCustom) {
            var name by remember { mutableStateOf("") }
            var brand by remember { mutableStateOf("") }
            var cal by remember { mutableStateOf("180") }
            var pro by remember { mutableStateOf("15") }
            var carb by remember { mutableStateOf("10") }
            var fat by remember { mutableStateOf("8") }
            var grams by remember { mutableStateOf("150") }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.productNameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text(strings.brandLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cal,
                        onValueChange = { cal = it.filter(Char::isDigit) },
                        label = { Text("kcal/100g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = grams,
                        onValueChange = { grams = it.filter(Char::isDigit) },
                        label = { Text(strings.servingGrams) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pro,
                        onValueChange = { pro = it.filter(Char::isDigit) },
                        label = { Text(strings.protein) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carb,
                        onValueChange = { carb = it.filter(Char::isDigit) },
                        label = { Text(strings.carbs) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter(Char::isDigit) },
                        label = { Text(strings.fats) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(onClick = { showCreateCustom = false }, modifier = Modifier.weight(1f)) {
                        Text(strings.cancel)
                    }
                    BrutalistActionButton(
                        text = strings.saveAndLog,
                        enabled = name.isNotBlank(),
                        onClick = {
                            onCreateCustom(
                                name,
                                brand,
                                cal.toIntOrNull() ?: 0,
                                pro.toIntOrNull() ?: 0,
                                carb.toIntOrNull() ?: 0,
                                fat.toIntOrNull() ?: 0,
                                (grams.toIntOrNull() ?: 100).coerceIn(1, 5000),
                                selectedSlot
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(strings.searchTunisianFoods) },
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(onClick = { showCreateCustom = true }) {
                Text(strings.addCustomFood, style = MaterialTheme.typography.labelLarge, color = tokens.cobaltAccent)
            }

            val q = searchQuery.trim().lowercase()
            val filteredCatalog = TounsiFitCatalog.foods.filter {
                q.isEmpty() || it.localizedName(language).lowercase().contains(q) || it.brand.lowercase().contains(q)
            }
            val filteredCustom = customProducts.filter {
                q.isEmpty() || it.name.lowercase().contains(q) || it.brand.lowercase().contains(q)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredCatalog, key = { it.id }) { item ->
                    Surface(
                        onClick = {
                            servingGrams = item.defaultServingGrams
                            selectedCatalogItem = item
                        },
                        shape = RoundedCornerShape(4.dp),
                        color = tokens.cardSurfaceAlt,
                        border = BorderStroke(1.5.dp, tokens.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (item.imageRes != null) {
                                val isCutout = item.category in setOf("Packaged", "Pantry", "Dairy")
                                Image(
                                    painter = painterResource(id = item.imageRes),
                                    contentDescription = item.localizedName(language),
                                    contentScale = if (isCutout) ContentScale.Fit else ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isCutout) androidx.compose.ui.graphics.Color.White else tokens.cardSurface)
                                        .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.localizedName(language), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${item.brand} • ${item.defaultServingGrams}g",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.inkMuted
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(tokens.yellowAccent)
                                    .border(1.dp, tokens.border, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${item.caloriesPer100g} KCAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.onYellowAccent
                                )
                            }
                        }
                    }
                }
                items(filteredCustom, key = { "custom_${it.id}" }) { item ->
                    Surface(
                        onClick = {
                            servingGrams = 100
                            selectedCustomItem = item
                        },
                        shape = RoundedCornerShape(4.dp),
                        color = tokens.cardSurfaceAlt,
                        border = BorderStroke(1.5.dp, tokens.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = item.brand.ifBlank { "Community" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.inkMuted
                                )
                            }
                            Text(
                                text = "${item.caloriesPer100g} KCAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.cobaltAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
