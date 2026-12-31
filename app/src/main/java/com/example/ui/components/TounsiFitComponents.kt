package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.i18n.LocalTounsiFitStrings
import com.example.ui.theme.ArchivoBlackFamily
import com.example.ui.theme.LocalTounsiBrutalistColors
import com.example.ui.theme.SpaceMonoFamily
import com.example.ui.theme.TounsiFitColors
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WaterWaveDeep
import com.example.ui.theme.WaterWaveLight
import kotlin.math.PI
import kotlin.math.sin

object TounsiRoutes {
    const val HOME = "home"
    const val MEALS = "meals"
    const val SCAN = "scan"
    const val WATER = "water"
    const val COMMUNITY = "community"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
}

data class DailyChartPoint(
    val dateKey: String,
    val dayLabel: String,
    val valueMl: Int
)

/**
 * Refined TounsiFit surface card combining TOUNSIFIT's bold palette with
 * smooth, GPU-accelerated Apple-style spring press feedback and rounded corners.
 */
@Composable
fun BrutalistCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    shadowColor: Color? = null,
    cornerRadius: Dp = 18.dp,
    shadowOffset: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalTounsiBrutalistColors.current
    val haptic = LocalHapticFeedback.current
    val bg = containerColor ?: tokens.cardSurface
    val rawStroke = borderColor ?: tokens.border
    val stroke = if (borderColor != null) rawStroke else rawStroke.copy(alpha = if (tokens.isDark) 0.16f else 0.12f)
    val effectiveRadius = if (cornerRadius <= 10.dp) 18.dp else cornerRadius
    val shape = RoundedCornerShape(effectiveRadius)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.972f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "card_scale"
    )
    val elevation = if (tokens.isDark) 0.dp else (if (shadowOffset > 2.dp) 6.dp else 4.dp)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = (shadowColor ?: Color.Black).copy(alpha = 0.10f),
                        spotColor = (shadowColor ?: Color.Black).copy(alpha = 0.14f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(bg)
            .border(1.25.dp, stroke, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = tokens.inkPrimary.copy(alpha = 0.12f)),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        }
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * Smooth, tactile TOUNSIFIT action button with GPU spring scale-down on press.
 */
@Composable
fun BrutalistActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
    shadowColor: Color? = null,
    pill: Boolean = false,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
) {
    val tokens = LocalTounsiBrutalistColors.current
    val haptic = LocalHapticFeedback.current
    val bg = if (enabled) (containerColor ?: tokens.yellowAccent) else tokens.cardSurfaceAlt
    val fg = if (enabled) (contentColor ?: tokens.onYellowAccent) else tokens.inkMuted
    val rawStroke = borderColor ?: tokens.border
    val stroke = if (enabled) rawStroke.copy(alpha = if (tokens.isDark) 0.22f else 0.18f) else rawStroke.copy(alpha = 0.10f)
    val shape = RoundedCornerShape(if (pill) 999.dp else 14.dp)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (enabled && !tokens.isDark) {
                    Modifier.shadow(
                        elevation = 3.dp,
                        shape = shape,
                        ambientColor = (shadowColor ?: Color.Black).copy(alpha = 0.10f),
                        spotColor = (shadowColor ?: Color.Black).copy(alpha = 0.16f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(bg)
            .border(1.25.dp, stroke, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = fg.copy(alpha = 0.14f)),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontFamily = ArchivoBlackFamily,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Apple-style sliding pill segmented control tinted with TOUNSIFIT Canary Yellow.
 */
@Composable
fun SlidingSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTags: List<String> = emptyList()
) {
    val tokens = LocalTounsiBrutalistColors.current
    val haptic = LocalHapticFeedback.current
    val count = options.size.coerceAtLeast(1)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(tokens.cardSurfaceAlt)
            .border(1.dp, tokens.border.copy(alpha = if (tokens.isDark) 0.16f else 0.12f), RoundedCornerShape(14.dp))
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / count
        val thumbOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex.coerceIn(0, count - 1),
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
            label = "segment_thumb"
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = if (tokens.isDark) 0.dp else 2.dp,
                    shape = RoundedCornerShape(10.dp),
                    ambientColor = Color.Black.copy(alpha = 0.12f),
                    spotColor = Color.Black.copy(alpha = 0.16f)
                )
                .clip(RoundedCornerShape(10.dp))
                .background(tokens.yellowAccent)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (selected) tokens.onYellowAccent else tokens.inkMuted,
                    animationSpec = tween(180),
                    label = "segment_text_$index"
                )
                val tag = testTags.getOrNull(index)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(index)
                            }
                        }
                        .then(if (!tag.isNullOrBlank()) Modifier.testTag(tag) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun BrutalistPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
    dotColor: Color? = null
) {
    val tokens = LocalTounsiBrutalistColors.current
    val bg = containerColor ?: tokens.yellowAccent
    val fg = contentColor ?: tokens.onYellowAccent
    val stroke = (borderColor ?: tokens.border).copy(alpha = if (borderColor != null) 0.85f else 0.18f)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, stroke, RoundedCornerShape(999.dp))
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = SpaceMonoFamily,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionMonoHeader(
    leftTag: String,
    modifier: Modifier = Modifier,
    rightTag: String? = null,
    tint: Color? = null
) {
    val tokens = LocalTounsiBrutalistColors.current
    val textColor = tint ?: tokens.inkMuted
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = leftTag.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = SpaceMonoFamily,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!rightTag.isNullOrBlank()) {
            Text(
                text = rightTag.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = SpaceMonoFamily,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Smooth GPU-translated marquee ticker strip ("EAT TOUNSI * LOG IT * ...").
 */
@Composable
fun MarqueeTickerBar(
    modifier: Modifier = Modifier,
    phrase: String = "EAT TOUNSI * LOG IT * TOUNSIFIT CLUB * TRAIN HARD *"
) {
    val tokens = LocalTounsiBrutalistColors.current
    val transition = rememberInfiniteTransition(label = "tounsi_marquee")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "marquee_progress"
    )

    val chunks = remember(phrase) {
        phrase.split("*").map { it.trim() }.filter { it.isNotEmpty() }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tokens.marqueeBg)
            .border(1.25.dp, tokens.border.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(vertical = 9.dp)
            .clipToBounds()
    ) {
        Layout(
            content = {
                repeat(2) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(end = 14.dp)
                    ) {
                        chunks.forEach { chunk ->
                            Text(
                                text = chunk,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = ArchivoBlackFamily,
                                color = tokens.marqueeText,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "*",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = ArchivoBlackFamily,
                                color = tokens.marqueeStar,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        ) { measurables, constraints ->
            val looseConstraints = constraints.copy(maxWidth = Int.MAX_VALUE)
            val placeables = measurables.map { it.measure(looseConstraints) }
            val singleWidth = placeables.firstOrNull()?.width ?: 0
            val height = placeables.maxOfOrNull { it.height } ?: 0
            layout(constraints.maxWidth, height) {
                if (singleWidth > 0) {
                    placeables.getOrNull(0)?.placeWithLayer(0, 0) {
                        translationX = -progress * singleWidth
                    }
                    placeables.getOrNull(1)?.placeWithLayer(singleWidth, 0) {
                        translationX = -progress * singleWidth
                    }
                }
            }
        }
    }
}

@Composable
fun BrutalistViewfinderFrame(
    modifier: Modifier = Modifier,
    bracketColor: Color = TounsiFitColors.PitchBlack,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        content()
        Canvas(modifier = Modifier.matchParentSize()) {
            val len = 24.dp.toPx()
            val stroke = 3.dp.toPx()
            val pad = 12.dp.toPx()
            val w = size.width
            val h = size.height
            drawLine(bracketColor, Offset(pad, pad), Offset(pad + len, pad), stroke, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + len), stroke, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(w - pad - len, pad), Offset(w - pad, pad), stroke, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad, pad + len), stroke, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(pad, h - pad), Offset(pad + len, h - pad), stroke, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(pad, h - pad - len), Offset(pad, h - pad), stroke, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(w - pad - len, h - pad), Offset(w - pad, h - pad), stroke, cap = StrokeCap.Round)
            drawLine(bracketColor, Offset(w - pad, h - pad - len), Offset(w - pad, h - pad), stroke, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun CalorieRingProgress(
    caloriesIn: Int,
    calorieGoal: Int,
    remainingLabel: String,
    overGoalLabel: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTounsiBrutalistColors.current
    val ratio = if (calorieGoal > 0) (caloriesIn.toFloat() / calorieGoal).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = ratio,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "calorie_ring"
    )
    val trackColor = tokens.cardSurfaceAlt
    val primaryColor = tokens.yellowAccent
    val secondaryColor = tokens.cobaltAccent
    val overColor = tokens.redAccent
    val isOver = caloriesIn > calorieGoal
    val diff = kotlin.math.abs(calorieGoal - caloriesIn)

    Box(
        modifier = modifier.size(192.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 18.dp.toPx()
            val inset = strokePx / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - strokePx - 4.dp.toPx(), size.height - strokePx - 4.dp.toPx())
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0.001f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = if (isOver) {
                            listOf(overColor, overColor)
                        } else {
                            listOf(primaryColor, secondaryColor, primaryColor)
                        }
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = caloriesIn.toString(),
                style = MaterialTheme.typography.displaySmall,
                color = tokens.inkPrimary
            )
            Text(
                text = "/ $calorieGoal KCAL",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.inkMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isOver) overColor else tokens.yellowAccent)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isOver) "$diff $overGoalLabel" else "$diff $remainingLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOver) Color.White else tokens.onYellowAccent
                )
            }
        }
    }
}

@Composable
fun MacroProgressRow(
    icon: ImageVector,
    label: String,
    currentG: Int,
    targetG: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTounsiBrutalistColors.current
    val progress = if (targetG > 0) (currentG.toFloat() / targetG).coerceIn(0f, 1f) else 0f
    val animated by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
        label = "macro_$label"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (accentColor == TounsiFitColors.CanaryYellow) TounsiFitColors.PitchBlack else Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.inkPrimary
                )
                Text(
                    text = "${currentG}G / ${targetG}G",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.inkMuted
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(tokens.cardSurfaceAlt)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animated)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
fun WaterWaveSphere(
    currentMl: Int,
    goalMl: Int,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTounsiBrutalistColors.current
    val ratio = if (goalMl > 0) (currentMl.toFloat() / goalMl).coerceIn(0f, 1f) else 0f
    val animatedLevel by animateFloatAsState(
        targetValue = ratio,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 180f),
        label = "water_level"
    )
    val transition = rememberInfiniteTransition(label = "wave_motion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val sphereBg = tokens.cardSurfaceAlt
    val percent = (ratio * 100).toInt()
    val textColor = if (animatedLevel > 0.52f) Color.White else tokens.inkPrimary

    Box(
        modifier = modifier
            .size(176.dp)
            .clip(CircleShape)
            .border(2.dp, tokens.cobaltAccent.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val circlePath = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
            }
            drawCircle(color = sphereBg, radius = radius)

            clipPath(circlePath) {
                if (animatedLevel > 0.005f) {
                    val waterTop = size.height * (1f - animatedLevel)
                    val waveAmp = 7.dp.toPx() * (1f - kotlin.math.abs(animatedLevel - 0.5f) * 0.55f)

                    val backPath = Path().apply {
                        moveTo(0f, size.height)
                        lineTo(0f, waterTop)
                        var x = 0f
                        while (x <= size.width) {
                            val y = waterTop + sin((x / size.width) * 2f * PI.toFloat() + phase + 1.4f) * waveAmp
                            lineTo(x, y)
                            x += 8f
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path = backPath, color = WaterWaveLight.copy(alpha = 0.65f))

                    val frontPath = Path().apply {
                        moveTo(0f, size.height)
                        lineTo(0f, waterTop)
                        var x = 0f
                        while (x <= size.width) {
                            val y = waterTop + sin((x / size.width) * 2.2f * PI.toFloat() - phase) * waveAmp
                            lineTo(x, y)
                            x += 8f
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(
                        path = frontPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(WaterBlue, WaterWaveDeep),
                            startY = waterTop,
                            endY = size.height
                        )
                    )
                }
            }
        }
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.displaySmall,
            color = textColor
        )
    }
}

@Composable
fun WeeklyHydrationChart(
    points: List<DailyChartPoint>,
    goalMl: Int,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTounsiBrutalistColors.current
    val haptic = LocalHapticFeedback.current
    var selectedIdx by remember(points) { mutableIntStateOf((points.size - 1).coerceAtLeast(0)) }
    val selected = points.getOrNull(selectedIdx)
    val maxVal = maxOf(goalMl, points.maxOfOrNull { it.valueMl } ?: 2500, 500)

    Column(modifier = modifier.fillMaxWidth()) {
        if (selected != null) {
            Box(
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(tokens.yellowAccent)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "${selected.dayLabel.uppercase()}: ${selected.valueMl} ML",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.onYellowAccent
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEachIndexed { index, point ->
                val targetRatio = (point.valueMl.toFloat() / maxVal).coerceIn(0.08f, 1f)
                val animatedRatio by animateFloatAsState(
                    targetValue = targetRatio,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    label = "bar_$index"
                )
                val isSelected = index == selectedIdx
                val barColor by animateColorAsState(
                    targetValue = when {
                        isSelected -> tokens.yellowAccent
                        point.valueMl >= goalMl -> tokens.cobaltAccent
                        else -> tokens.cardSurfaceAlt
                    },
                    animationSpec = tween(220),
                    label = "bar_color_$index"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedIdx = index
                        }
                        .padding(horizontal = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .fillMaxHeight(animatedRatio)
                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(barColor)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = point.dayLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) tokens.inkPrimary else tokens.inkMuted,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}

@Composable
fun UserAvatarBadge(
    displayName: String,
    photoUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTounsiBrutalistColors.current
    val initials = displayName.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "TF" }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = tokens.yellowAccent,
        border = BorderStroke(1.5.dp, tokens.border.copy(alpha = 0.25f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .testTag("profile_avatar_button")
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = ArchivoBlackFamily,
                    color = tokens.onYellowAccent
                )
            }
        }
    }
}

@Composable
fun TounsiBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    val haptic = LocalHapticFeedback.current
    val scanSelected = currentRoute == TounsiRoutes.SCAN
    val scanScale by animateFloatAsState(
        targetValue = if (scanSelected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "scan_fab_scale"
    )

    Surface(
        color = TounsiFitColors.PitchBlack.copy(alpha = 0.96f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.12f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(
                        label = strings.navHome,
                        selected = currentRoute == TounsiRoutes.HOME,
                        selectedIcon = Icons.Filled.Home,
                        unselectedIcon = Icons.Outlined.Home,
                        tag = "nav_home",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(TounsiRoutes.HOME) }
                    )
                    BottomNavItem(
                        label = strings.navMeals,
                        selected = currentRoute == TounsiRoutes.MEALS,
                        selectedIcon = Icons.Filled.Restaurant,
                        unselectedIcon = Icons.Outlined.Restaurant,
                        tag = "nav_meals",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(TounsiRoutes.MEALS) }
                    )

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.offset(y = (-8).dp)
                        ) {
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onNavigate(TounsiRoutes.SCAN)
                                },
                                shape = CircleShape,
                                color = TounsiFitColors.CanaryYellow,
                                contentColor = TounsiFitColors.PitchBlack,
                                shadowElevation = 6.dp,
                                border = BorderStroke(
                                    width = if (scanSelected) 2.5.dp else 1.5.dp,
                                    color = if (scanSelected) TounsiFitColors.TunisianRed else TounsiFitColors.CreamCanvas
                                ),
                                modifier = Modifier
                                    .size(54.dp)
                                    .graphicsLayer {
                                        scaleX = scanScale
                                        scaleY = scanScale
                                    }
                                    .testTag("nav_scan")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.QrCodeScanner,
                                        contentDescription = strings.navScan
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.navScan,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (scanSelected) TounsiFitColors.CanaryYellow else TounsiFitColors.CreamCanvas.copy(alpha = 0.85f),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    BottomNavItem(
                        label = strings.navWater,
                        selected = currentRoute == TounsiRoutes.WATER,
                        selectedIcon = Icons.Filled.WaterDrop,
                        unselectedIcon = Icons.Outlined.WaterDrop,
                        tag = "nav_water",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(TounsiRoutes.WATER) }
                    )
                    BottomNavItem(
                        label = strings.navCommunity,
                        selected = currentRoute == TounsiRoutes.COMMUNITY,
                        selectedIcon = Icons.Filled.Groups,
                        unselectedIcon = Icons.Outlined.Groups,
                        tag = "nav_community",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(TounsiRoutes.COMMUNITY) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val tint by animateColorAsState(
        targetValue = if (selected) TounsiFitColors.CanaryYellow else TounsiFitColors.MutedGrayDark,
        animationSpec = tween(180),
        label = "nav_tint_$tag"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "nav_scale_$tag"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, color = TounsiFitColors.CanaryYellow.copy(alpha = 0.18f))
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 2.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TounsiNavRail(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val strings = LocalTounsiFitStrings.current
    NavigationRail(containerColor = TounsiFitColors.PitchBlack) {
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = currentRoute == TounsiRoutes.HOME,
            onClick = { onNavigate(TounsiRoutes.HOME) },
            icon = { Icon(if (currentRoute == TounsiRoutes.HOME) Icons.Filled.Home else Icons.Outlined.Home, strings.navHome) },
            label = { Text(strings.navHome, style = MaterialTheme.typography.labelSmall) }
        )
        NavigationRailItem(
            selected = currentRoute == TounsiRoutes.MEALS,
            onClick = { onNavigate(TounsiRoutes.MEALS) },
            icon = { Icon(if (currentRoute == TounsiRoutes.MEALS) Icons.Filled.Restaurant else Icons.Outlined.Restaurant, strings.navMeals) },
            label = { Text(strings.navMeals, style = MaterialTheme.typography.labelSmall) }
        )
        NavigationRailItem(
            selected = currentRoute == TounsiRoutes.SCAN,
            onClick = { onNavigate(TounsiRoutes.SCAN) },
            icon = { Icon(Icons.Filled.QrCodeScanner, strings.navScan) },
            label = { Text(strings.navScan, style = MaterialTheme.typography.labelSmall) }
        )
        NavigationRailItem(
            selected = currentRoute == TounsiRoutes.WATER,
            onClick = { onNavigate(TounsiRoutes.WATER) },
            icon = { Icon(if (currentRoute == TounsiRoutes.WATER) Icons.Filled.WaterDrop else Icons.Outlined.WaterDrop, strings.navWater) },
            label = { Text(strings.navWater, style = MaterialTheme.typography.labelSmall) }
        )
        NavigationRailItem(
            selected = currentRoute == TounsiRoutes.COMMUNITY,
            onClick = { onNavigate(TounsiRoutes.COMMUNITY) },
            icon = { Icon(if (currentRoute == TounsiRoutes.COMMUNITY) Icons.Filled.Groups else Icons.Outlined.Groups, strings.navCommunity) },
            label = { Text(strings.navCommunity, style = MaterialTheme.typography.labelSmall) }
        )
    }
}
