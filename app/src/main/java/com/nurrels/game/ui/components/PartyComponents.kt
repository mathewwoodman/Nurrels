package com.nurrels.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.data.GameCategory
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.Team
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun NeonBackground(
    accentColor: Color = NurrelsColors.Cyan,
    secondaryAccent: Color = NurrelsColors.Magenta,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NurrelsColors.Background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.10f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.12f, size.height * 0.10f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryAccent.copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.86f),
                    radius = size.width * 0.76f
                ),
                radius = size.width * 0.76f,
                center = Offset(size.width * 0.88f, size.height * 0.86f)
            )
        }
        content()
    }
}

@Composable
fun NeonActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradient: List<Color> = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8)),
    textColor: Color = Color(0xFF071A19),
    enabled: Boolean = true,
    height: Dp = 58.dp,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val activeGradient = if (enabled) gradient else listOf(Color(0xFF2E2A52), Color(0xFF252142))
    val activeTextColor = if (enabled) textColor else NurrelsColors.TextMuted

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = activeGradient.first(),
                spotColor = activeGradient.first()
            ),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(activeGradient)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 18.dp)
            ) {
                if (leadingContent != null) {
                    leadingContent()
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    color = activeTextColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ScoreboardBar(
    teams: List<Team>,
    currentTeamIndex: Int,
    targetScore: Int?,
    isCompetitive: Boolean,
    titleOverride: String? = null,
    onHomeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onHomeClick,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(NurrelsColors.SurfaceElevated)
                .border(1.dp, NurrelsColors.CardBorder, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = "Home",
                tint = NurrelsColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        if (isCompetitive && teams.isNotEmpty()) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                teams.forEachIndexed { index, team ->
                    val isActive = index == currentTeamIndex
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isActive) team.color.copy(alpha = 0.18f) else NurrelsColors.Surface,
                        border = BorderStroke(
                            width = if (isActive) 2.dp else 1.dp,
                            color = if (isActive) team.color else NurrelsColors.CardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = team.name,
                                color = if (isActive) Color.White else NurrelsColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (targetScore != null) "${team.score}/$targetScore" else "${team.score}",
                                color = team.color,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = NurrelsColors.Surface,
                border = BorderStroke(1.dp, NurrelsColors.CardBorder)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = titleOverride ?: "FREE-FOR-ALL PARTY",
                        color = NurrelsColors.Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AudioWaveformView(
    bars: List<Float>,
    progress: Float,
    isPlaying: Boolean,
    activeColor: Color,
    inactiveColor: Color = Color(0xFF39326B),
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(64.dp)
) {
    val displayBars = remember(bars) {
        if (bars.isEmpty()) List(32) { i ->
            0.2f + 0.55f * abs(sin((i + 1) * 0.45f))
        } else bars
    }

    val pulseTransition = rememberInfiniteTransition(label = "wavePulse")
    val pulsePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulsePhase"
    )

    Canvas(modifier = modifier) {
        val count = displayBars.size
        if (count == 0) return@Canvas
        val gap = size.width / (count * 2.1f)
        val barWidth = (size.width - gap * (count - 1)) / count
        val centerY = size.height / 2f

        for (i in 0 until count) {
            val frac = i.toFloat() / count.toFloat()
            val played = isPlaying && frac <= progress
            val wobble = if (isPlaying) {
                1f + 0.14f * sin(pulsePhase + i * 0.45f)
            } else 1f
            val h = (displayBars[i] * size.height * 0.92f * wobble).coerceIn(8f, size.height)
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = if (played) activeColor else if (isPlaying) activeColor.copy(alpha = 0.35f) else inactiveColor,
                topLeft = Offset(x, centerY - h / 2f),
                size = Size(barWidth.coerceAtLeast(3f), h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun LiveMicWaveform(
    bars: List<Float>,
    color: Color = NurrelsColors.Coral,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(74.dp)
) {
    val padded = remember(bars) {
        val target = 36
        if (bars.size >= target) bars.takeLast(target)
        else List(target - bars.size) { 0.08f } + bars
    }
    Canvas(modifier = modifier) {
        val count = padded.size
        val gap = size.width / (count * 2.2f)
        val barWidth = (size.width - gap * (count - 1)) / count
        val centerY = size.height / 2f
        for (i in 0 until count) {
            val h = (padded[i] * size.height * 0.95f).coerceIn(8f, size.height)
            val x = i * (barWidth + gap)
            val alpha = 0.35f + 0.65f * (i.toFloat() / count.toFloat())
            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(x, centerY - h / 2f),
                size = Size(barWidth.coerceAtLeast(3f), h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

/**
 * Tactile vertical Slot / Ticker Wheel:
 * Players swipe UP (or tap Spin) to launch tiles with momentum, hearing crisp clicks
 * and haptic ticks as categories fly through the neon selector frame.
 */
@Composable
fun TopicTickerWheel(
    categories: List<GameCategory>,
    onTick: (Float) -> Unit,
    onLanded: (GameCategory) -> Unit,
    modifier: Modifier = Modifier,
    spinTriggerCount: Int = 0
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val scrollIndex = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastTickIndex by remember { mutableIntStateOf(0) }
    var dragVelocityAccum by remember { mutableFloatStateOf(0f) }

    fun launchSpin(extraTiles: Int) {
        if (isSpinning || categories.isEmpty()) return
        isSpinning = true
        scope.launch {
            val current = scrollIndex.value
            val target = floor(current) + extraTiles + Random.nextInt(categories.size)
            scrollIndex.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = 2700,
                    easing = CubicBezierEasing(0.12f, 0.88f, 0.18f, 1.0f)
                )
            ) {
                val stepped = value.roundToInt()
                if (stepped != lastTickIndex) {
                    lastTickIndex = stepped
                    val progress = ((value - current) / (target - current).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    onTick(1.18f - progress * 0.35f)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            val finalIdx = ((scrollIndex.value.roundToInt() % categories.size) + categories.size) % categories.size
            isSpinning = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLanded(categories[finalIdx])
        }
    }

    LaunchedEffect(spinTriggerCount) {
        if (spinTriggerCount > 0) {
            launchSpin(extraTiles = 18 + Random.nextInt(8))
        }
    }

    val currentPos = scrollIndex.value
    val centerTile = currentPos.roundToInt()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(NurrelsColors.Surface.copy(alpha = 0.85f))
            .border(1.5.dp, NurrelsColors.CardBorder, RoundedCornerShape(28.dp))
            .pointerInput(isSpinning) {
                detectVerticalDragGestures(
                    onDragStart = { dragVelocityAccum = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        if (!isSpinning) {
                            // Swipe UP -> negative dragAmount -> advances wheel forward
                            dragVelocityAccum += -dragAmount
                            scope.launch {
                                val nextVal = scrollIndex.value + (-dragAmount / 130f)
                                scrollIndex.snapTo(nextVal)
                                val stepped = nextVal.roundToInt()
                                if (stepped != lastTickIndex) {
                                    lastTickIndex = stepped
                                    onTick(1.05f)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        }
                    },
                    onDragEnd = {
                        if (!isSpinning) {
                            val power = (abs(dragVelocityAccum) / 55f).roundToInt().coerceIn(14, 28)
                            launchSpin(extraTiles = power)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Render 5 visible tiles around the current center index with 3D depth scaling
        for (offset in -2..2) {
            val tileIndex = centerTile + offset
            val catIdx = ((tileIndex % categories.size) + categories.size) % categories.size
            val cat = categories[catIdx]
            val distFromCenter = tileIndex - currentPos
            val absDist = abs(distFromCenter)
            val scale = (1f - absDist * 0.14f).coerceIn(0.68f, 1.04f)
            val alpha = (1f - absDist * 0.36f).coerceIn(0.18f, 1f)
            val yOffsetDp = distFromCenter * 74f

            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(66.dp)
                    .graphicsLayer {
                        translationY = yOffsetDp * density
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        rotationX = (distFromCenter * -16f).coerceIn(-40f, 40f)
                    },
                shape = RoundedCornerShape(18.dp),
                color = if (absDist < 0.45f) {
                    cat.accentColor.copy(alpha = 0.22f)
                } else {
                    NurrelsColors.SurfaceElevated
                },
                border = BorderStroke(
                    width = if (absDist < 0.45f) 2.dp else 1.dp,
                    color = if (absDist < 0.45f) cat.accentColor else NurrelsColors.CardBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = cat.emoji, fontSize = 26.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = cat.name.uppercase(),
                        color = if (absDist < 0.45f) Color.White else NurrelsColors.TextSecondary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }

        // Center glowing selector indicator arrows on left & right
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(74.dp)
                .border(
                    width = 2.5.dp,
                    brush = Brush.horizontalGradient(listOf(NurrelsColors.Cyan, NurrelsColors.Magenta)),
                    shape = RoundedCornerShape(20.dp)
                )
        )
    }
}

/**
 * Chunky 3D-styled Neon Die that tumbles wildly when shaken or tapped, landing on 1..4 words.
 */
@Composable
fun TumblingNeonDice(
    displayFace: Int,
    isRolling: Boolean,
    accentColor: Color,
    onTapRoll: () -> Unit
) {
    val rotZ = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isRolling) {
        if (isRolling) {
            launch {
                scale.animateTo(1.14f, tween(140))
            }
            while (isRolling) {
                rotZ.animateTo(rotZ.value + 95f, tween(95, easing = LinearEasing))
            }
        } else {
            val snapped = (rotZ.value / 360f).roundToInt() * 360f
            launch { rotZ.animateTo(snapped, tween(280)) }
            launch {
                scale.animateTo(1.18f, tween(110))
                scale.animateTo(1.0f, tween(220))
            }
        }
    }

    Box(
        modifier = Modifier
            .size(164.dp)
            .graphicsLayer {
                rotationZ = rotZ.value
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(22.dp, RoundedCornerShape(34.dp), ambientColor = accentColor, spotColor = accentColor)
            .clip(RoundedCornerShape(34.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF28225A), Color(0xFF151234))
                )
            )
            .border(3.dp, accentColor, RoundedCornerShape(34.dp))
            .clickable(enabled = !isRolling) { onTapRoll() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(116.dp)) {
            val pipR = size.width * 0.11f
            val left = size.width * 0.24f
            val mid = size.width * 0.50f
            val right = size.width * 0.76f
            val top = size.height * 0.24f
            val bottom = size.height * 0.76f

            val pips: List<Offset> = when (displayFace.coerceIn(1, 4)) {
                1 -> listOf(Offset(mid, mid))
                2 -> listOf(Offset(left, top), Offset(right, bottom))
                3 -> listOf(Offset(left, top), Offset(mid, mid), Offset(right, bottom))
                else -> listOf(
                    Offset(left, top),
                    Offset(right, top),
                    Offset(left, bottom),
                    Offset(right, bottom)
                )
            }

            for (pos in pips) {
                drawCircle(
                    color = accentColor.copy(alpha = 0.28f),
                    radius = pipR * 1.6f,
                    center = pos
                )
                drawCircle(
                    color = Color.White,
                    radius = pipR,
                    center = pos
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val xFrac: Float,
    val startY: Float,
    val speedY: Float,
    val driftX: Float,
    val size: Float,
    val color: Color,
    val spinSpeed: Float
)

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val palette = listOf(
        NurrelsColors.Cyan,
        NurrelsColors.Magenta,
        NurrelsColors.Gold,
        NurrelsColors.Purple,
        NurrelsColors.Lime
    )
    val particles = remember {
        List(52) {
            ConfettiParticle(
                xFrac = Random.nextFloat(),
                startY = -Random.nextFloat() * 0.45f,
                speedY = 0.45f + Random.nextFloat() * 0.65f,
                driftX = (Random.nextFloat() - 0.5f) * 0.16f,
                size = 8f + Random.nextFloat() * 10f,
                color = palette[Random.nextInt(palette.size)],
                spinSpeed = (Random.nextFloat() - 0.5f) * 8f
            )
        }
    }

    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            anim.snapTo(0f)
            anim.animateTo(1f, tween(3400, easing = LinearEasing))
            delay(50)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = anim.value
        for (p in particles) {
            val y = (p.startY + t * p.speedY * 1.45f) * size.height
            if (y < -20f || y > size.height + 20f) continue
            val x = (p.xFrac + sin(t * 6.28f + p.xFrac * 10f) * p.driftX) * size.width
            val alpha = (1f - (t - 0.72f).coerceAtLeast(0f) / 0.28f).coerceIn(0f, 1f)
            val w = p.size * (0.4f + 0.6f * abs(cos(t * p.spinSpeed * 3.14f)))
            drawRoundRect(
                color = p.color.copy(alpha = alpha),
                topLeft = Offset(x, y),
                size = Size(w, p.size * 1.4f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}
