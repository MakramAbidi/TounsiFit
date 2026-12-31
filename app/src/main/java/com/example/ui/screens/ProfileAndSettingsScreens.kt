package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.UserProfile
import com.example.ui.components.BrutalistActionButton
import com.example.ui.components.BrutalistCard
import com.example.ui.components.BrutalistPillBadge
import com.example.ui.components.SectionMonoHeader
import com.example.ui.components.SlidingSegmentedControl
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.ui.theme.TounsiFitColors
import java.util.Locale

@Composable
fun ProfileScreen(
    profile: UserProfile,
    userEmail: String?,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onSaveProfile: (String, Int, Double, Int, Int, Int, Int) -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val uriHandler = LocalUriHandler.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    val bmi = profile.bmi
    val bmiCategory = when {
        bmi < 18.5 -> strings.bmiUnderweight
        bmi < 25.0 -> strings.bmiNormal
        bmi < 30.0 -> strings.bmiOverweight
        else -> strings.bmiObese
    }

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
                    Text(
                        text = strings.profileTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.inkPrimary
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_settings_button")
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = strings.settingsTitle,
                            tint = tokens.inkPrimary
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
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionMonoHeader(
                            leftTag = "01 / ATHLETE CARD",
                            rightTag = "36°48' N / 10°11' E"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            UserAvatarBadge(
                                displayName = profile.displayName,
                                photoUrl = profile.photoUrl,
                                onClick = { showEditDialog = true },
                                modifier = Modifier.size(62.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName.uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = tokens.inkPrimary
                                )
                                if (!userEmail.isNullOrBlank()) {
                                    Text(
                                        text = userEmail,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.inkMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                BrutalistPillBadge(
                                    text = "${strings.levelLabel} ${profile.level} • ${profile.xp} ${strings.xpUnit}",
                                    containerColor = tokens.yellowAccent,
                                    contentColor = tokens.onYellowAccent
                                )
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("edit_profile_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = tokens.inkPrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = tokens.border, thickness = 1.5.dp)
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatColumn(value = "${profile.heightCm} CM", label = strings.heightLabel)
                            StatColumn(value = String.format(Locale.US, "%.1f KG", profile.weightKg), label = strings.weightLabel)
                            StatColumn(value = "${profile.age}", label = strings.ageLabel)
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            color = tokens.yellowAccent,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(2.dp, tokens.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.bmiLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.onYellowAccent
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.1f", bmi),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = tokens.onYellowAccent
                                    )
                                }
                                Surface(
                                    color = TounsiFitColors.PitchBlack,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = bmiCategory,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TounsiFitColors.CanaryYellow,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionMonoHeader(leftTag = strings.dailyGoalsTitle)
                Spacer(modifier = Modifier.height(8.dp))
                BrutalistCard(
                    containerColor = tokens.cardSurface,
                    cornerRadius = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GoalRow(
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = TounsiFitColors.TunisianRed,
                            title = strings.caloriesGoalLabel,
                            value = "${profile.calorieGoal} kcal",
                            editLabel = strings.edit,
                            onEdit = { showEditDialog = true }
                        )
                        HorizontalDivider(color = tokens.border, thickness = 1.dp)
                        GoalRow(
                            icon = Icons.Rounded.WaterDrop,
                            tint = TounsiFitColors.CobaltElectric,
                            title = strings.waterGoalLabel,
                            value = "${profile.waterGoalMl} ml",
                            editLabel = strings.edit,
                            onEdit = { showEditDialog = true }
                        )
                        HorizontalDivider(color = tokens.border, thickness = 1.dp)
                        GoalRow(
                            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            tint = TounsiFitColors.CanaryYellow,
                            title = strings.stepsGoalLabel,
                            value = "${profile.stepGoal}",
                            editLabel = strings.edit,
                            onEdit = { showEditDialog = true }
                        )
                    }
                }
            }

            // TOUNSIFIT Plan Preview Cards matching screenshots 130 & 131
            item {
                SectionMonoHeader(
                    leftTag = strings.planSectionTag,
                    rightTag = strings.planSectionHeadline
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BrutalistCard(
                        containerColor = tokens.cardSurface,
                        cornerRadius = 10.dp,
                        onClick = { uriHandler.openUri("https://tounsifit.me/") }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.planFreeTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.inkMuted
                            )
                            Text(
                                text = strings.planFreeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = ArchivoBlackFamily,
                                color = tokens.inkPrimary
                            )
                            Text(
                                text = strings.planFreePrice,
                                style = MaterialTheme.typography.headlineSmall,
                                color = tokens.inkPrimary
                            )
                            Text(
                                text = "✓ Manual meal & macro logging\n✓ Daily calorie & protein goals\n✓ Tunisian dish library",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.inkMuted
                            )
                        }
                    }

                    BrutalistCard(
                        containerColor = TounsiFitColors.CanaryYellow,
                        borderColor = TounsiFitColors.PitchBlack,
                        shadowColor = tokens.hardShadow,
                        cornerRadius = 10.dp,
                        onClick = { uriHandler.openUri("https://tounsifit.me/") }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.planProTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = TounsiFitColors.PitchBlack
                            )
                            Text(
                                text = strings.planProTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = ArchivoBlackFamily,
                                color = TounsiFitColors.PitchBlack
                            )
                            Text(
                                text = strings.planProPrice,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TounsiFitColors.PitchBlack
                            )
                            Text(
                                text = "✓ Unlimited AI plate scans\n✓ Daily Derja Coach check-ins\n✓ Ramadan & Cheat Day Mode",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TounsiFitColors.PitchBlack
                            )
                        }
                    }
                }
            }

            item {
                BrutalistCard(
                    onClick = onOpenSettings,
                    containerColor = tokens.cardSurface,
                    cornerRadius = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = tokens.cobaltAccent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = tokens.inkPrimary)
                    }
                }
            }

            item {
                BrutalistActionButton(
                    text = strings.logout,
                    containerColor = tokens.redAccent,
                    contentColor = Color.White,
                    onClick = { showLogoutConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("logout_button")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.versionFooter,
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(profile.displayName) }
        var height by remember { mutableStateOf(profile.heightCm.toString()) }
        var weight by remember { mutableStateOf(profile.weightKg.toString()) }
        var age by remember { mutableStateOf(profile.age.toString()) }
        var calGoal by remember { mutableStateOf(profile.calorieGoal.toString()) }
        var waterGoal by remember { mutableStateOf(profile.waterGoalMl.toString()) }
        var stepGoal by remember { mutableStateOf(profile.stepGoal.toString()) }

        val liveHeight = (height.toIntOrNull() ?: profile.heightCm).coerceIn(80, 250)
        val liveWeight = (weight.toDoubleOrNull() ?: profile.weightKg).coerceIn(25.0, 300.0)
        val liveMeters = liveHeight / 100.0
        val liveBmi = if (liveMeters > 0.0) liveWeight / (liveMeters * liveMeters) else 0.0
        val liveBmiCat = when {
            liveBmi < 18.5 -> strings.bmiUnderweight
            liveBmi < 25.0 -> strings.bmiNormal
            liveBmi < 30.0 -> strings.bmiOverweight
            else -> strings.bmiObese
        }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            shape = RoundedCornerShape(8.dp),
            title = { Text(strings.edit, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.profileTitle) },
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it.filter(Char::isDigit) },
                            label = { Text(strings.heightLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text(strings.weightLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it.filter(Char::isDigit) },
                            label = { Text(strings.ageLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        color = tokens.yellowAccent,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.5.dp, tokens.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.bmiLabel}: ${String.format(Locale.US, "%.1f", liveBmi)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.onYellowAccent
                            )
                            Text(
                                text = liveBmiCat,
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.cobaltAccent
                            )
                        }
                    }
                    OutlinedTextField(
                        value = calGoal,
                        onValueChange = { calGoal = it.filter(Char::isDigit) },
                        label = { Text(strings.caloriesGoalLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = waterGoal,
                            onValueChange = { waterGoal = it.filter(Char::isDigit) },
                            label = { Text(strings.waterGoalLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = stepGoal,
                            onValueChange = { stepGoal = it.filter(Char::isDigit) },
                            label = { Text(strings.stepsGoalLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProfile(
                            name.ifBlank { profile.displayName },
                            height.toIntOrNull() ?: profile.heightCm,
                            weight.toDoubleOrNull() ?: profile.weightKg,
                            age.toIntOrNull() ?: profile.age,
                            calGoal.toIntOrNull() ?: profile.calorieGoal,
                            waterGoal.toIntOrNull() ?: profile.waterGoalMl,
                            stepGoal.toIntOrNull() ?: profile.stepGoal
                        )
                        showEditDialog = false
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            shape = RoundedCornerShape(8.dp),
            title = { Text(strings.logoutConfirmTitle, style = MaterialTheme.typography.headlineSmall) },
            text = { Text(strings.logoutConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onSignOut()
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(strings.logout)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    currentLanguage: AppLanguage,
    notificationsEnabled: Boolean,
    onBack: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val uriHandler = LocalUriHandler.current
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }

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
                            contentDescription = strings.profileTitle,
                            tint = tokens.inkPrimary
                        )
                    }
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.inkPrimary
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            item {
                BrutalistCard(
                    containerColor = tokens.cardSurface,
                    cornerRadius = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingIconBadge(Icons.Rounded.Notifications, TounsiFitColors.CobaltElectric, Color.White)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.notificationsTitle, style = MaterialTheme.typography.labelLarge)
                                Text(strings.notificationsSubtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.inkMuted)
                            }
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = onToggleNotifications
                            )
                        }
                        HorizontalDivider(color = tokens.border, thickness = 1.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingIconBadge(Icons.Rounded.DarkMode, TounsiFitColors.CanaryYellow, TounsiFitColors.PitchBlack)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.darkModeTitle, style = MaterialTheme.typography.labelLarge)
                                Text(strings.darkModeSubtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.inkMuted)
                            }
                            Switch(
                                checked = isDarkMode,
                                onCheckedChange = onToggleDarkMode,
                                modifier = Modifier.testTag("dark_mode_switch")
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
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SettingIconBadge(Icons.Rounded.Language, TounsiFitColors.TunisianRed, Color.White)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(strings.languageTitle, style = MaterialTheme.typography.labelLarge)
                                Text(strings.languageSubtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.inkMuted)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        val langOptions = AppLanguage.entries
                        SlidingSegmentedControl(
                            options = langOptions.map { it.label },
                            selectedIndex = langOptions.indexOf(currentLanguage).coerceAtLeast(0),
                            onSelect = { idx -> langOptions.getOrNull(idx)?.let(onSelectLanguage) },
                            testTags = langOptions.map { "settings_lang_${it.code}" }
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
                    Column(modifier = Modifier.padding(6.dp)) {
                        InfoNavRow(Icons.AutoMirrored.Rounded.OpenInNew, TounsiFitColors.CanaryYellow, TounsiFitColors.PitchBlack, strings.visitOfficialSite) {
                            uriHandler.openUri("https://tounsifit.me/")
                        }
                        HorizontalDivider(color = tokens.border, thickness = 1.dp)
                        InfoNavRow(Icons.Rounded.PrivacyTip, TounsiFitColors.CobaltElectric, Color.White, strings.privacyTitle) {
                            infoDialogTitle = strings.privacyTitle
                        }
                        HorizontalDivider(color = tokens.border, thickness = 1.dp)
                        InfoNavRow(Icons.AutoMirrored.Rounded.HelpOutline, TounsiFitColors.TunisianRed, Color.White, strings.helpTitle) {
                            infoDialogTitle = strings.helpTitle
                        }
                        HorizontalDivider(color = tokens.border, thickness = 1.dp)
                        InfoNavRow(Icons.Rounded.Description, TounsiFitColors.PitchBlack, TounsiFitColors.CanaryYellow, strings.termsTitle) {
                            infoDialogTitle = strings.termsTitle
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    val dialogTitle = infoDialogTitle
    if (dialogTitle != null) {
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            shape = RoundedCornerShape(8.dp),
            title = { Text(dialogTitle, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = "${strings.privacyNote}\n\n${strings.versionFooter}",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = { infoDialogTitle = null }, shape = RoundedCornerShape(4.dp)) {
                    Text(strings.confirm)
                }
            }
        )
    }
}

@Composable
private fun StatColumn(value: String, label: String) {
    val tokens = LocalTounsiBrutalistColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = ArchivoBlackFamily,
            color = tokens.inkPrimary
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = tokens.inkMuted)
    }
}

@Composable
private fun GoalRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    value: String,
    editLabel: String,
    onEdit: () -> Unit
) {
    val tokens = LocalTounsiBrutalistColors.current
    val fg = if (tint == TounsiFitColors.CanaryYellow) TounsiFitColors.PitchBlack else Color.White
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingIconBadge(icon, tint, fg)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = tokens.inkPrimary)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = tokens.inkMuted)
        }
        TextButton(onClick = onEdit) {
            Text(editLabel, style = MaterialTheme.typography.labelMedium, color = tokens.cobaltAccent)
        }
    }
}

@Composable
private fun SettingIconBadge(icon: ImageVector, bg: Color, tint: Color) {
    val tokens = LocalTounsiBrutalistColors.current
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, tokens.border.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun InfoNavRow(
    icon: ImageVector,
    bg: Color,
    tint: Color,
    title: String,
    onClick: () -> Unit
) {
    val tokens = LocalTounsiBrutalistColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingIconBadge(icon, bg, tint)
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, style = MaterialTheme.typography.labelLarge, color = tokens.inkPrimary, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = tokens.inkPrimary)
    }
}
