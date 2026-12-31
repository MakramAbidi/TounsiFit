package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.ChallengeDefinition
import com.example.data.model.ChallengeProgress
import com.example.data.model.DailyStats
import com.example.data.model.LeaderboardEntry
import com.example.data.model.TounsiFitCatalog
import com.example.data.model.UserProfile
import com.example.ui.components.BrutalistActionButton
import com.example.ui.components.BrutalistCard
import com.example.ui.components.BrutalistPillBadge
import com.example.ui.components.SectionMonoHeader
import com.example.ui.components.SlidingSegmentedControl
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.ui.theme.TounsiFitColors
import com.example.ui.viewmodel.UiState

@Composable
fun CommunityScreen(
    currentUserId: String,
    profile: UserProfile,
    todayStats: DailyStats,
    challengeProgress: List<ChallengeProgress>,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    language: AppLanguage,
    onToggleChallenge: (String, Boolean, Double) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Challenges, 1 = Leaderboard
    val progressMap = remember(challengeProgress) { challengeProgress.associateBy { it.challengeId } }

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
                    Column {
                        Text(
                            text = strings.clubBannerTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.cobaltAccent
                        )
                        Text(
                            text = strings.communityTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.inkPrimary
                        )
                    }
                    BrutalistPillBadge(
                        text = "🔥 ${profile.streakDays} ${strings.daysUnit}",
                        containerColor = tokens.yellowAccent,
                        contentColor = tokens.onYellowAccent
                    )
                }
            }

            item {
                BrutalistCard(
                    containerColor = TounsiFitColors.CobaltElectric,
                    borderColor = tokens.border,
                    shadowColor = tokens.yellowAccent,
                    cornerRadius = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SectionMonoHeader(
                            leftTag = "${strings.levelLabel} ${profile.level}",
                            rightTag = "36°48' N / 10°11' E",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "${profile.xp} ${strings.xpUnit}",
                            style = MaterialTheme.typography.displaySmall,
                            color = TounsiFitColors.CanaryYellow
                        )
                        Text(
                            text = "💪 ${strings.clubBannerHeadline}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }

            item {
                SlidingSegmentedControl(
                    options = listOf(strings.challengesTab, strings.leaderboardTab),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    testTags = listOf("community_challenges_tab", "community_leaderboard_tab")
                )
            }

            if (selectedTab == 0) {
                items(TounsiFitCatalog.challenges.size, key = { TounsiFitCatalog.challenges[it].id }) { idx ->
                    val def = TounsiFitCatalog.challenges[idx]
                    val saved = progressMap[def.id]
                    val joined = saved?.joined ?: false
                    val liveRatio = computeLiveChallengeProgress(def, profile, todayStats)
                    val shownRatio = if (joined) maxOf(liveRatio, saved?.progressRatio ?: 0.0) else 0.0

                    ChallengeCard(
                        index = idx + 1,
                        def = def,
                        language = language,
                        joined = joined,
                        progressRatio = shownRatio,
                        onToggleJoin = { onToggleChallenge(def.id, joined, liveRatio) }
                    )
                }
            } else {
                when (leaderboardState) {
                    UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = tokens.cobaltAccent)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            BrutalistCard(
                                containerColor = tokens.redAccent,
                                cornerRadius = 8.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = leaderboardState.message,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val entries = leaderboardState.data
                        if (entries.isNotEmpty()) {
                            item {
                                LeaderboardPodium(
                                    topThree = entries.take(3),
                                    currentUserId = currentUserId
                                )
                            }
                            itemsIndexed(entries, key = { _, e -> e.userId }) { index, entry ->
                                val isMe = entry.userId == currentUserId
                                BrutalistCard(
                                    containerColor = if (isMe) tokens.yellowAccent else tokens.cardSurface,
                                    cornerRadius = 6.dp,
                                    shadowOffset = 3.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "#${index + 1}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontFamily = ArchivoBlackFamily,
                                            color = if (isMe) tokens.onYellowAccent else tokens.cobaltAccent,
                                            modifier = Modifier.width(38.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isMe) "${entry.displayName} (${strings.youLabel})" else entry.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isMe) tokens.onYellowAccent else tokens.inkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${strings.levelLabel} ${entry.level}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isMe) tokens.onYellowAccent else tokens.inkMuted
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (isMe) TounsiFitColors.PitchBlack else tokens.cardSurfaceAlt)
                                                .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${entry.xp} ${strings.xpUnit}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isMe) TounsiFitColors.CanaryYellow else tokens.inkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun computeLiveChallengeProgress(
    def: ChallengeDefinition,
    profile: UserProfile,
    stats: DailyStats
): Double {
    return when (def.metricType) {
        "WATER" -> (stats.waterMl.toDouble() / profile.waterGoalMl.coerceAtLeast(500)).coerceIn(0.0, 1.0)
        "STEPS" -> (stats.steps.toDouble() / profile.stepGoal.coerceAtLeast(1000)).coerceIn(0.0, 1.0)
        "CALORIES" -> (stats.caloriesIn.toDouble() / profile.calorieGoal.coerceAtLeast(800)).coerceIn(0.0, 1.0)
        else -> {
            val w = (stats.waterMl.toDouble() / profile.waterGoalMl.coerceAtLeast(500)).coerceIn(0.0, 1.0)
            val c = (stats.caloriesIn.toDouble() / profile.calorieGoal.coerceAtLeast(800)).coerceIn(0.0, 1.0)
            ((w + c) / 2.0).coerceIn(0.0, 1.0)
        }
    }
}

@Composable
private fun ChallengeCard(
    index: Int,
    def: ChallengeDefinition,
    language: AppLanguage,
    joined: Boolean,
    progressRatio: Double,
    onToggleJoin: () -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val tokens = LocalTounsiBrutalistColors.current
    val title = when (language) {
        AppLanguage.FR -> def.titleFr
        AppLanguage.AR -> def.titleAr
        AppLanguage.EN -> def.titleEn
    }
    val desc = when (language) {
        AppLanguage.FR -> def.descFr
        AppLanguage.AR -> def.descAr
        AppLanguage.EN -> def.descEn
    }
    val (emoji, accent) = when (def.iconKey) {
        "WATER" -> "💧" to TounsiFitColors.CobaltElectric
        "STEPS" -> "💪" to TounsiFitColors.CanaryYellow
        "MACROS" -> "🍛" to TounsiFitColors.TunisianRed
        else -> "🌙" to TounsiFitColors.CobaltElectric
    }
    val pct = (progressRatio * 100).toInt()

    BrutalistCard(
        containerColor = tokens.cardSurface,
        cornerRadius = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            SectionMonoHeader(
                leftTag = String.format(java.util.Locale.US, "%02d / CHALLENGE", index),
                rightTag = "${def.durationDays} ${strings.daysUnit}"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                        .border(1.5.dp, tokens.border, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = ArchivoBlackFamily,
                        color = tokens.inkPrimary
                    )
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.inkMuted
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                BrutalistActionButton(
                    text = if (joined) strings.joinedBadge else strings.joinChallenge,
                    pill = true,
                    containerColor = if (joined) tokens.cardSurfaceAlt else tokens.yellowAccent,
                    contentColor = if (joined) tokens.inkPrimary else tokens.onYellowAccent,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    onClick = onToggleJoin,
                    modifier = Modifier.width(104.dp)
                )
            }
            if (joined) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PROGRESS",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.inkMuted
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.cobaltAccent
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val animatedRatio by animateFloatAsState(
                    targetValue = progressRatio.toFloat().coerceIn(0f, 1f),
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
                    label = "challenge_progress_${def.id}"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.cardSurfaceAlt)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedRatio)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(accent)
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardPodium(
    topThree: List<LeaderboardEntry>,
    currentUserId: String
) {
    val tokens = LocalTounsiBrutalistColors.current
    val first = topThree.getOrNull(0)
    val second = topThree.getOrNull(1)
    val third = topThree.getOrNull(2)

    BrutalistCard(
        containerColor = tokens.cardSurface,
        cornerRadius = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            if (second != null) {
                PodiumColumn(rank = 2, entry = second, heightDp = 76, color = TounsiFitColors.CobaltElectric, isMe = second.userId == currentUserId)
            }
            if (first != null) {
                PodiumColumn(rank = 1, entry = first, heightDp = 104, color = TounsiFitColors.CanaryYellow, isMe = first.userId == currentUserId)
            }
            if (third != null) {
                PodiumColumn(rank = 3, entry = third, heightDp = 62, color = TounsiFitColors.TunisianRed, isMe = third.userId == currentUserId)
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    rank: Int,
    entry: LeaderboardEntry,
    heightDp: Int,
    color: Color,
    isMe: Boolean
) {
    val tokens = LocalTounsiBrutalistColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(96.dp)
    ) {
        if (rank == 1) {
            Text(text = "👑", style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = entry.displayName.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = tokens.inkPrimary,
            fontWeight = if (isMe) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${entry.xp} XP",
            style = MaterialTheme.typography.labelSmall,
            color = tokens.inkMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                .background(color),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                shape = CircleShape,
                color = TounsiFitColors.PitchBlack,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(26.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelSmall,
                        color = TounsiFitColors.CanaryYellow
                    )
                }
            }
        }
    }
}
