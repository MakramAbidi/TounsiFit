package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DailyStats
import com.example.data.model.UserProfile
import com.example.ui.components.BrutalistActionButton
import com.example.ui.components.BrutalistCard
import com.example.ui.components.DailyChartPoint
import com.example.ui.components.SectionMonoHeader
import com.example.ui.components.WaterWaveSphere
import com.example.ui.components.WeeklyHydrationChart
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.util.DateUtil
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterScreen(
    profile: UserProfile,
    todayStats: DailyStats,
    allDailyStats: List<DailyStats>,
    language: AppLanguage,
    onBack: () -> Unit,
    onAddWater: (Int, String) -> Unit,
    onSaveHydrationGoal: (Int, Int, Boolean) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val locale = when (language) {
        AppLanguage.FR -> Locale.FRENCH
        AppLanguage.AR -> Locale("ar")
        AppLanguage.EN -> Locale.ENGLISH
    }
    var customAmountText by remember { mutableStateOf("") }
    var showGoalSheet by remember { mutableStateOf(false) }

    val statsMap = remember(allDailyStats) { allDailyStats.associateBy { it.dateKey } }
    val chartPoints = remember(statsMap, todayStats, language) {
        DateUtil.last7DateKeys().map { dateKey ->
            val ml = if (dateKey == todayStats.dateKey) todayStats.waterMl else (statsMap[dateKey]?.waterMl ?: 0)
            DailyChartPoint(
                dateKey = dateKey,
                dayLabel = DateUtil.shortDayLabel(dateKey, locale),
                valueMl = ml
            )
        }
    }

    val remainingMl = (profile.waterGoalMl - todayStats.waterMl).coerceAtLeast(0)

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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = strings.hydrationTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.inkPrimary
                        )
                        Text(
                            text = "01 / HYDRATION STATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.cobaltAccent
                        )
                    }
                    IconButton(
                        onClick = { showGoalSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hydration_settings_button")
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = strings.hydrationGoalTitle,
                            tint = tokens.inkPrimary
                        )
                    }
                }
            }

            item {
                BrutalistCard(
                    containerColor = tokens.cardSurface,
                    shadowColor = tokens.cobaltAccent,
                    cornerRadius = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        WaterWaveSphere(
                            currentMl = todayStats.waterMl,
                            goalMl = profile.waterGoalMl
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format(Locale.US, "%.1fL", todayStats.waterMl / 1000f),
                                style = MaterialTheme.typography.headlineMedium,
                                color = tokens.inkPrimary
                            )
                            Text(
                                text = " / ${String.format(Locale.US, "%.1fL", profile.waterGoalMl / 1000f)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.inkMuted,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(tokens.yellowAccent)
                                .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${remainingMl}ML ${strings.remaining}",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onYellowAccent
                            )
                        }
                    }
                }
            }

            item {
                SectionMonoHeader(
                    leftTag = strings.quickAdd,
                    rightTag = "36°48' N / 10°11' E"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(250, 500, 750).forEach { ml ->
                        BrutalistCard(
                            onClick = {
                                onAddWater(ml, String.format(strings.addedWaterMsg, ml))
                            },
                            containerColor = tokens.cardSurface,
                            shadowColor = tokens.cobaltAccent,
                            cornerRadius = 6.dp,
                            shadowOffset = 3.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("water_quick_${ml}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(tokens.cobaltAccent)
                                        .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WaterDrop,
                                        contentDescription = "${ml}ml",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${ml}ML",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = ArchivoBlackFamily,
                                    color = tokens.inkPrimary
                                )
                                Text(
                                    text = "+ LOG",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.cobaltAccent
                                )
                            }
                        }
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
                        Text(
                            text = strings.customAmount,
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customAmountText,
                                onValueChange = { customAmountText = it.filter(Char::isDigit).take(4) },
                                placeholder = { Text("300") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("water_custom_input")
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            BrutalistActionButton(
                                text = "+",
                                enabled = (customAmountText.toIntOrNull() ?: 0) in 10..5000,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                                onClick = {
                                    val ml = customAmountText.toIntOrNull() ?: 0
                                    if (ml in 10..5000) {
                                        onAddWater(ml, String.format(strings.addedWaterMsg, ml))
                                        customAmountText = ""
                                    }
                                },
                                modifier = Modifier.testTag("water_custom_add_button")
                            )
                        }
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
                        Text(
                            text = strings.weeklyConsumption,
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        WeeklyHydrationChart(
                            points = chartPoints,
                            goalMl = profile.waterGoalMl
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showGoalSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGoalSheet = false },
            containerColor = tokens.cardSurface,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            var goalInput by remember { mutableStateOf(profile.waterGoalMl.toString()) }
            var remindersOn by remember { mutableStateOf(profile.notificationsEnabled) }
            var intervalHours by remember { mutableIntStateOf(profile.reminderIntervalHours) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = strings.hydrationGoalTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = tokens.inkPrimary
                )
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it.filter(Char::isDigit).take(4) },
                    label = { Text(strings.dailyGoalMl) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = tokens.cobaltAccent)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = strings.remindersLabel, style = MaterialTheme.typography.titleSmall)
                    }
                    Switch(checked = remindersOn, onCheckedChange = { remindersOn = it })
                }
                Text(text = strings.reminderIntervalLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(1, 2, 4).forEach { hrs ->
                        FilterChip(
                            selected = intervalHours == hrs,
                            onClick = { intervalHours = hrs },
                            label = { Text("${hrs}h") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tokens.yellowAccent,
                                selectedLabelColor = tokens.onYellowAccent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                BrutalistActionButton(
                    text = strings.save,
                    onClick = {
                        val goal = (goalInput.toIntOrNull() ?: profile.waterGoalMl).coerceIn(500, 8000)
                        onSaveHydrationGoal(goal, intervalHours, remindersOn)
                        showGoalSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
