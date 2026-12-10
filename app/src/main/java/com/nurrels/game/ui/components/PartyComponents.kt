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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.R
import com.nurrels.game.data.GameCategory
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.GameMode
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
    mode: GameMode,
    teams: List<Team>,
    currentTeamIndex: Int,
    targetScore: Int?,
    coopScore: Int,
    streakCount: Int,
    roundNumber: Int = 1,
    coopTotalRounds: Int? = null,
    trailingContent: (@Composable () -> Unit)? = null,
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

        when (mode) {
            GameMode.BATTLE_TEAMS, GameMode.BATTLE_1V1 -> {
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
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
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
            }

            GameMode.SOLO -> {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = NurrelsColors.Surface,
                    border = BorderStroke(1.5.dp, NurrelsColors.Gold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val roundText = if (coopTotalRounds != null) "R$roundNumber/$coopTotalRounds" else "R$roundNumber"
                        Text(
                            text = "SOLO $roundText  •  $coopScore PTS",
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                        if (streakCount >= 2) {
                            Text(
                                text = "🔥 $streakCount",
                                color = NurrelsColors.Cyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            GameMode.COOP -> {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = NurrelsColors.Surface,
                    border = BorderStroke(1.5.dp, NurrelsColors.Cyan.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val roundText = if (coopTotalRounds != null) "R$roundNumber/$coopTotalRounds" else "R$roundNumber"
                        Text(
                            text = "CO-OP $roundText  •  $coopScore PTS",
                            color = NurrelsColors.Cyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                        if (streakCount >= 2) {
                            Text(
                                text = "🔥 $streakCount",
                                color = NurrelsColors.Gold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            GameMode.FREE_PLAY -> {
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
                            text = "FREE PLAY",
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            GameMode.KARAOKE, GameMode.TAPE_ROT, GameMode.BLITZ -> {
                val (label, accent) = when (mode) {
                    GameMode.KARAOKE -> "🎤 KARAOKE" to NurrelsColors.Magenta
                    GameMode.TAPE_ROT -> "📼 TAPE ROT" to NurrelsColors.Gold
                    else -> "⚡ 60s BLITZ" to NurrelsColors.Cyan
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = NurrelsColors.Surface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        if (trailingContent != null) {
            Spacer(Modifier.width(8.dp))
            trailingContent()
        } else if (streakCount >= 2 && mode != GameMode.COOP && mode != GameMode.SOLO) {
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NurrelsColors.Gold.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, NurrelsColors.Gold)
            ) {
                Text(
                    text = "🔥$streakCount",
                    color = NurrelsColors.Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun SpriteSheetAnimation(
    drawableRes: Int,
    modifier: Modifier = Modifier,
    columns: Int = 4,
    rows: Int = 4,
    frameIndex: Int? = null,
    fps: Int = 10,
    loop: Boolean = true
) {
    val sheet: ImageBitmap = ImageBitmap.imageResource(id = drawableRes)
    val totalFrames = columns * rows
    var autoFrame by remember(drawableRes) { mutableIntStateOf(0) }

    LaunchedEffect(drawableRes, frameIndex, fps, loop) {
        if (frameIndex != null) return@LaunchedEffect
        val frameDelayMs = (1000L / fps.coerceAtLeast(1))
        autoFrame = 0
        while (true) {
            delay(frameDelayMs)
            if (autoFrame + 1 < totalFrames) {
                autoFrame += 1
            } else if (loop) {
                autoFrame = 0
            } else {
                break
            }
        }
    }

    val currentFrame = (frameIndex ?: autoFrame).coerceIn(0, totalFrames - 1)
    val col = currentFrame % columns
    val row = currentFrame / columns

    Canvas(modifier = modifier) {
        val cellW = sheet.width / columns
        val cellH = sheet.height / rows
        drawImage(
            image = sheet,
            srcOffset = IntOffset(col * cellW, row * cellH),
            srcSize = IntSize(cellW, cellH),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1))
        )
    }
}

val SlurDisplayFontFamily = FontFamily(
    Font(R.font.slur_display_italic, FontWeight.Bold, FontStyle.Italic)
)

/**
 * Subtle pulsing crimson screen-wide aura shown while recording (zero vibration hum in mic).
 */
@Composable
fun RecordingPulseAura(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isActive) return
    val pulse = rememberInfiniteTransition(label = "recordAuraPulse")
    val auraAlpha by pulse.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "recordAuraAlpha"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF1E4D).copy(alpha = auraAlpha),
                        NurrelsColors.Magenta.copy(alpha = auraAlpha * 0.50f),
                        Color.Transparent
                    )
                )
            )
    )
}

/**
 * Centered cassette spool that wraps its [content] (Record button or Countdown Timer)
 * mathematically dead-center right inside the cassette reel hub!
 * - Smoother, slightly slower tape-deck spin (~9 fps normal, ~12.8 fps final 5s, ~10.4 fps reverse wind).
 * - Every 8 consecutive frames [base..base+7] complete a seamless 360° revolution while `base` unwinds 0 -> 8.
 */
@Composable
fun CenteredCassetteReel(
    isActive: Boolean,
    reverse: Boolean = false,
    progress: Float = 0f,
    isUrgent: Boolean = false,
    reelSize: Dp = 264.dp,
    visibleWhenIdle: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    var spinPhase by remember { mutableIntStateOf(0) }

    LaunchedEffect(isActive, reverse, isUrgent) {
        if (!isActive) return@LaunchedEffect
        val delayMs = when {
            reverse -> 96L      // ~10.4 fps smooth reverse tape wind while recording
            isUrgent -> 78L     // ~12.8 fps heightened spin in final 5 seconds
            else -> 112L        // ~9 fps classic cassette deck unwind
        }
        while (true) {
            delay(delayMs)
            spinPhase = if (reverse) (spinPhase + 7) % 8 else (spinPhase + 1) % 8
        }
    }

    val baseFrame = if (reverse) 0 else (progress.coerceIn(0f, 1f) * 8f).roundToInt().coerceIn(0, 8)
    val frameIndex = if (isActive) (baseFrame + spinPhase).coerceIn(0, 15) else baseFrame

    val pulse = rememberInfiniteTransition(label = "cassetteReelPulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isActive && reverse) 1.045f else if (isActive && isUrgent) 1.06f else 1.0f,
        animationSpec = infiniteRepeatable(tween(if (reverse) 500 else 320), RepeatMode.Reverse),
        label = "cassetteReelScale"
    )

    val reelAlpha = when {
        !isActive && !visibleWhenIdle -> 0f
        reverse && isActive -> 0.42f
        isUrgent -> 0.50f
        isActive -> 0.36f
        else -> 0.22f
    }

    Box(
        modifier = modifier.size(reelSize),
        contentAlignment = Alignment.Center
    ) {
        if (reelAlpha > 0f) {
            SpriteSheetAnimation(
                drawableRes = R.drawable.sprite_timer,
                columns = 4,
                rows = 4,
                frameIndex = frameIndex,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = reelAlpha
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
            )
        }
        content()
    }
}

/**
 * Unified Hold-to-Record circular button mathematically centered inside the reverse-spinning
 * cassette reel hub. Dragging your thumb off the button in ANY direction cleanly cancels the
 * recording on release (shows subtle dim + X icon while dragged off, snaps back if slid back on).
 */
@Composable
fun HoldToRecordButton(
    isRecording: Boolean,
    isProcessing: Boolean,
    enabled: Boolean = true,
    buttonSize: Dp = 122.dp,
    reelSize: Dp = 246.dp,
    glowColor: Color = NurrelsColors.Coral,
    onEnsureMicPermission: (() -> Unit) -> Unit,
    onStartRecording: () -> Unit,
    onCompleteRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDraggedOff by remember { mutableStateOf(false) }

    val latestEnsurePerm = androidx.compose.runtime.rememberUpdatedState(onEnsureMicPermission)
    val latestStart = androidx.compose.runtime.rememberUpdatedState(onStartRecording)
    val latestComplete = androidx.compose.runtime.rememberUpdatedState(onCompleteRecording)
    val latestCancel = androidx.compose.runtime.rememberUpdatedState(onCancelRecording)

    LaunchedEffect(isRecording) {
        if (!isRecording) isDraggedOff = false
    }

    CenteredCassetteReel(
        isActive = isRecording && !isDraggedOff,
        reverse = true,
        reelSize = reelSize,
        visibleWhenIdle = false,
        modifier = modifier
    ) {
        val activeGlow = if (isDraggedOff) Color(0xFF475569) else glowColor
        Box(
            modifier = Modifier
                .size(buttonSize)
                .shadow(
                    elevation = if (isRecording && !isDraggedOff) 34.dp else 14.dp,
                    shape = CircleShape,
                    ambientColor = activeGlow,
                    spotColor = activeGlow
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        when {
                            isDraggedOff -> listOf(Color(0xFF475569), Color(0xFF1E293B))
                            isRecording -> listOf(Color(0xFFFF1E4D), Color(0xFFB50026))
                            else -> listOf(NurrelsColors.Coral, NurrelsColors.Magenta)
                        }
                    )
                )
                .border(
                    width = if (isRecording) 5.dp else 3.dp,
                    color = Color.White.copy(
                        alpha = when {
                            isDraggedOff -> 0.45f
                            isRecording -> 0.80f
                            else -> 0.25f
                        }
                    ),
                    shape = CircleShape
                )
                .pointerInput(enabled, isProcessing) {
                    if (!enabled || isProcessing) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        isDraggedOff = false
                        var startedHere = false
                        latestEnsurePerm.value {
                            startedHere = true
                            latestStart.value()
                        }

                        val center = Offset(size.width / 2f, size.height / 2f)
                        val cancelRadius = size.width * 0.72f
                        var cancelled = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: event.changes.firstOrNull()
                            if (change == null) {
                                cancelled = true
                                break
                            }
                            val dist = (change.position - center).getDistance()
                            val outside = dist > cancelRadius
                            if (outside != isDraggedOff) {
                                isDraggedOff = outside
                            }
                            if (!change.pressed) {
                                cancelled = isDraggedOff
                                break
                            }
                        }

                        isDraggedOff = false
                        if (startedHere) {
                            if (cancelled) {
                                latestCancel.value()
                            } else {
                                latestComplete.value()
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            when {
                isProcessing -> {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp)
                    )
                }
                isDraggedOff -> {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cancel",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(50.dp)
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Hold to Record",
                        tint = Color.White,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }
        }
    }
}

/**
 * Glossy neon-gradient italic geometric timer matching the SLUR wordmark PNG aesthetic.
 */
@Composable
fun NeonSlurTimerText(
    secondsLeft: Int,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val isUrgent = isRunning && secondsLeft <= 5
    val isWarn = isRunning && secondsLeft in 6..10
    val pulse = rememberInfiniteTransition(label = "neonTimerPulse")
    val urgentScale by pulse.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isUrgent) 1.12f else 1.0f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "neonTimerScale"
    )

    val text = String.format("0:%02d", secondsLeft.coerceAtLeast(0))
    val gradientColors = when {
        isUrgent -> listOf(Color(0xFFFF2A54), Color(0xFFFF3CAC), Color(0xFFFF8FA3))
        isWarn -> listOf(Color(0xFFFFE066), Color(0xFFFF9F1C), Color(0xFFFF5D73))
        else -> listOf(Color(0xFFFF3CAC), Color(0xFF9B5DE5), Color(0xFF00F5D4))
    }
    val glowColor = when {
        isUrgent -> Color(0xFFFF2A54)
        isWarn -> Color(0xFFFFD166)
        else -> Color(0xFF00F5D4)
    }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = urgentScale
            scaleY = urgentScale
            alpha = if (isRunning) 1f else 0.72f
        },
        contentAlignment = Alignment.Center
    ) {
        // 3D deep purple extrusion shadow behind the neon letters
        Text(
            text = text,
            style = TextStyle(
                fontFamily = SlurDisplayFontFamily,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 3.sp,
                color = Color(0xFF28124D),
                shadow = Shadow(
                    color = glowColor.copy(alpha = 0.75f),
                    offset = Offset(0f, 0f),
                    blurRadius = 26f
                )
            ),
            modifier = Modifier.graphicsLayer {
                translationX = 3f
                translationY = 5f
            }
        )
        // Bright outer neon outline stroke
        Text(
            text = text,
            style = TextStyle(
                fontFamily = SlurDisplayFontFamily,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 3.sp,
                brush = Brush.horizontalGradient(
                    gradientColors.map { it.copy(alpha = 0.95f) }
                ),
                drawStyle = Stroke(width = 6f)
            )
        )
        // Glossy magenta -> purple -> cyan main fill matching the SLUR wordmark PNG
        Text(
            text = text,
            style = TextStyle(
                fontFamily = SlurDisplayFontFamily,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 3.sp,
                brush = Brush.horizontalGradient(gradientColors)
            )
        )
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
        .height(54.dp)
) {
    val displayBars = remember(bars) {
        if (bars.isEmpty()) List(30) { i ->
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
            val wobble = if (isPlaying) 1f + 0.14f * sin(pulsePhase + i * 0.45f) else 1f
            val h = (displayBars[i] * size.height * 0.92f * wobble).coerceIn(6f, size.height)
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
        .height(64.dp)
) {
    val padded = remember(bars) {
        val target = 34
        if (bars.size >= target) bars.takeLast(target)
        else List(target - bars.size) { 0.08f } + bars
    }
    Canvas(modifier = modifier) {
        val count = padded.size
        val gap = size.width / (count * 2.2f)
        val barWidth = (size.width - gap * (count - 1)) / count
        val centerY = size.height / 2f
        for (i in 0 until count) {
            val h = (padded[i] * size.height * 0.95f).coerceIn(6f, size.height)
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
    var hasLanded by remember { mutableStateOf(false) }
    var lastTickIndex by remember { mutableIntStateOf(0) }
    var dragVelocityAccum by remember { mutableFloatStateOf(0f) }

    fun launchSpin(extraTiles: Int) {
        if (isSpinning || hasLanded || categories.isEmpty()) return
        isSpinning = true
        scope.launch {
            val current = scrollIndex.value
            val target = floor(current) + extraTiles + Random.nextInt(categories.size)
            scrollIndex.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = 2300,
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
            hasLanded = true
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
            .pointerInput(isSpinning, hasLanded) {
                detectVerticalDragGestures(
                    onDragStart = { dragVelocityAccum = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        if (!isSpinning && !hasLanded) {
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
                        if (!isSpinning && !hasLanded) {
                            val power = (abs(dragVelocityAccum) / 55f).roundToInt().coerceIn(14, 28)
                            launchSpin(extraTiles = power)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Unconfined 7-row 3D drum wheel spanning the full page with gentle top/bottom depth blur
        for (offset in -3..3) {
            val tileIndex = centerTile + offset
            val catIdx = ((tileIndex % categories.size) + categories.size) % categories.size
            val cat = categories[catIdx]
            val distFromCenter = tileIndex - currentPos
            val absDist = abs(distFromCenter)
            val isCenter = absDist < 0.46f
            val scale = (1.03f - absDist * 0.13f).coerceIn(0.64f, 1.04f)
            val alpha = (1f - absDist * 0.28f).coerceIn(0.12f, 1f)
            val yOffsetDp = distFromCenter * 82f
            val blurRadius = if (absDist <= 0.55f) 0.dp else ((absDist - 0.5f) * 2.1f).coerceIn(0f, 5f).dp

            val tileShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .height(74.dp)
                    .graphicsLayer {
                        translationY = yOffsetDp * density
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        rotationX = (distFromCenter * -19f).coerceIn(-52f, 52f)
                        cameraDistance = 14f * density
                    }
                    .then(if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier)
                    .clip(tileShape)
                    .background(
                        if (isCenter) {
                            Brush.horizontalGradient(
                                listOf(cat.accentColor.copy(alpha = 0.28f), cat.secondaryColor.copy(alpha = 0.18f))
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.03f))
                            )
                        }
                    )
                    .border(
                        width = if (isCenter) 2.5.dp else 1.dp,
                        brush = if (isCenter) {
                            Brush.horizontalGradient(listOf(NurrelsColors.Cyan, NurrelsColors.Magenta))
                        } else {
                            Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.06f)))
                        },
                        shape = tileShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = cat.emoji, fontSize = if (isCenter) 30.sp else 24.sp)
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = cat.name.uppercase(),
                        color = if (isCenter) Color.White else NurrelsColors.TextSecondary,
                        fontSize = if (isCenter) 20.sp else 17.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Soft top & bottom gradient vignettes melting the receding 3D wheel smoothly into the page
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(NurrelsColors.Background.copy(alpha = 0.92f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, NurrelsColors.Background.copy(alpha = 0.92f))
                    )
                )
        )
    }
}

/**
 * 1-4 Pip Neon Die with legendary special effects:
 * - Rolled 1: Heavenly golden spotlight beam from above + glowing halo sparkles!
 * - Rolled 4: Animated roaring flames + rising embers + crimson devil horns!
 */
@Composable
fun TumblingNeonDice(
    displayFace: Int,
    isRolling: Boolean,
    isFinalResult: Boolean,
    accentColor: Color,
    onTapRoll: () -> Unit
) {
    val rotZ = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }

    val isGoldenOne = isFinalResult && !isRolling && displayFace == 1
    val isDevilSix = isFinalResult && !isRolling && displayFace == 4

    val fxTransition = rememberInfiniteTransition(label = "diceFx")
    val fxPhase by fxTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Restart),
        label = "fxPhase"
    )

    LaunchedEffect(isRolling) {
        if (isRolling) {
            launch { scale.animateTo(1.14f, tween(140)) }
            while (isRolling) {
                rotZ.animateTo(rotZ.value + 95f, tween(90, easing = LinearEasing))
            }
        } else {
            val snapped = (rotZ.value / 360f).roundToInt() * 360f
            launch { rotZ.animateTo(snapped, tween(260)) }
            launch {
                scale.animateTo(1.22f, tween(110))
                scale.animateTo(1.0f, tween(220))
            }
        }
    }

    val dieBorderColor = when {
        isGoldenOne -> Color(0xFFFFE066)
        isDevilSix -> Color(0xFFFF3B00)
        else -> accentColor
    }

    Box(
        modifier = Modifier.size(250.dp),
        contentAlignment = Alignment.Center
    ) {
        // Golden Heavenly God-Ray Beam from above when landing on 1!
        if (isGoldenOne) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shimmer = 0.75f + 0.25f * sin(fxPhase)
                val beamPath = Path().apply {
                    moveTo(size.width * 0.28f, -size.height * 0.45f)
                    lineTo(size.width * 0.72f, -size.height * 0.45f)
                    lineTo(size.width * 0.98f, size.height * 0.95f)
                    lineTo(size.width * 0.02f, size.height * 0.95f)
                    close()
                }
                drawPath(
                    path = beamPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF3B0).copy(alpha = 0.62f * shimmer),
                            Color(0xFFFFD166).copy(alpha = 0.34f * shimmer),
                            Color.Transparent
                        )
                    )
                )
                // Radiant halo ring around the die
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFFE66D).copy(alpha = 0.48f * shimmer),
                            Color.Transparent
                        )
                    ),
                    radius = size.width * 0.56f
                )
                // Floating angelic sparkle dots
                for (i in 0 until 10) {
                    val angle = fxPhase * 0.6f + i * 0.628f
                    val rad = size.width * (0.34f + 0.08f * sin(fxPhase + i))
                    val sx = size.width / 2f + cos(angle) * rad
                    val sy = size.height / 2f + sin(angle) * rad - (i % 3) * 14f
                    drawCircle(
                        color = Color(0xFFFFF8D6).copy(alpha = 0.85f),
                        radius = 4f + (i % 3) * 2.5f,
                        center = Offset(sx, sy)
                    )
                }
            }
        }

        // Roaring Flames + Crimson Devil Horns when landing on 6!
        if (isDevilSix) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val flicker = sin(fxPhase * 2f)

                // Fiery hellfire aura behind die
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFF4500).copy(alpha = 0.62f),
                            Color(0xFFFF0033).copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    ),
                    radius = size.width * (0.52f + 0.04f * flicker)
                )

                // Animated layered flame tongues licking up behind & around the die
                for (i in 0 until 9) {
                    val frac = (i - 4) / 4f // -1..1
                    val baseX = cx + frac * size.width * 0.30f
                    val flameH = size.height * (0.38f + 0.12f * abs(sin(fxPhase * 2.1f + i * 1.1f)) - abs(frac) * 0.1f)
                    val sway = sin(fxPhase * 3f + i) * 14f
                    val flamePath = Path().apply {
                        moveTo(baseX - 24f, cy + 52f)
                        quadraticTo(baseX - 20f + sway * 0.5f, cy - flameH * 0.3f, baseX + sway, cy - flameH)
                        quadraticTo(baseX + 20f + sway * 0.5f, cy - flameH * 0.3f, baseX + 24f, cy + 52f)
                        close()
                    }
                    drawPath(
                        path = flamePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFE066),
                                Color(0xFFFF6B00),
                                Color(0xFFD90429).copy(alpha = 0.7f)
                            )
                        )
                    )
                }

                // Rising ember sparks
                for (e in 0 until 12) {
                    val t = ((fxPhase / 6.283f) + e * 0.17f) % 1f
                    val ex = cx + sin(e * 2.4f + t * 5f) * size.width * 0.36f
                    val ey = cy + 60f - t * size.height * 0.85f
                    drawCircle(
                        color = Color(0xFFFFD166).copy(alpha = (1f - t) * 0.95f),
                        radius = 3.5f + (1f - t) * 3f,
                        center = Offset(ex, ey)
                    )
                }
            }
        }

        // The Die Body
        Box(
            modifier = Modifier
                .size(164.dp)
                .graphicsLayer {
                    rotationZ = rotZ.value
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .shadow(24.dp, RoundedCornerShape(34.dp), ambientColor = dieBorderColor, spotColor = dieBorderColor)
                .clip(RoundedCornerShape(34.dp))
                .background(
                    Brush.linearGradient(
                        when {
                            isGoldenOne -> listOf(Color(0xFF47370A), Color(0xFF211805))
                            isDevilSix -> listOf(Color(0xFF4A0A14), Color(0xFF1F0409))
                            else -> listOf(Color(0xFF28225A), Color(0xFF151234))
                        }
                    )
                )
                .border(3.5.dp, dieBorderColor, RoundedCornerShape(34.dp))
                .clickable(enabled = !isRolling && !isFinalResult) { onTapRoll() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(116.dp)) {
                val pipR = size.width * 0.10f
                val left = size.width * 0.22f
                val mid = size.width * 0.50f
                val right = size.width * 0.78f
                val top = size.height * 0.22f
                val midY = size.height * 0.50f
                val bottom = size.height * 0.78f

                val pips: List<Offset> = when (displayFace.coerceIn(1, 6)) {
                    1 -> listOf(Offset(mid, midY))
                    2 -> listOf(Offset(left, top), Offset(right, bottom))
                    3 -> listOf(Offset(left, top), Offset(mid, midY), Offset(right, bottom))
                    4 -> listOf(
                        Offset(left, top), Offset(right, top),
                        Offset(left, bottom), Offset(right, bottom)
                    )
                    5 -> listOf(
                        Offset(left, top), Offset(right, top),
                        Offset(mid, midY),
                        Offset(left, bottom), Offset(right, bottom)
                    )
                    else -> listOf(
                        Offset(left, top), Offset(right, top),
                        Offset(left, midY), Offset(right, midY),
                        Offset(left, bottom), Offset(right, bottom)
                    )
                }

                val pipCore = when {
                    isGoldenOne -> Color(0xFFFFF3B0)
                    isDevilSix -> Color(0xFFFFD166)
                    else -> Color.White
                }

                for (pos in pips) {
                    drawCircle(
                        color = dieBorderColor.copy(alpha = 0.35f),
                        radius = pipR * 1.65f,
                        center = pos
                    )
                    drawCircle(
                        color = pipCore,
                        radius = pipR,
                        center = pos
                    )
                }
            }
        }

        // Sharp Curved Devil Horns popping right on top of the die when rolled a 6!
        if (isDevilSix) {
            Canvas(modifier = Modifier.size(210.dp)) {
                val leftHorn = Path().apply {
                    moveTo(size.width * 0.22f, size.height * 0.20f)
                    quadraticTo(size.width * 0.08f, size.height * 0.06f, size.width * 0.15f, -size.height * 0.04f)
                    quadraticTo(size.width * 0.25f, size.height * 0.07f, size.width * 0.35f, size.height * 0.17f)
                    close()
                }
                val rightHorn = Path().apply {
                    moveTo(size.width * 0.78f, size.height * 0.20f)
                    quadraticTo(size.width * 0.92f, size.height * 0.06f, size.width * 0.85f, -size.height * 0.04f)
                    quadraticTo(size.width * 0.75f, size.height * 0.07f, size.width * 0.65f, size.height * 0.17f)
                    close()
                }
                val hornBrush = Brush.verticalGradient(
                    listOf(Color(0xFFFF2A54), Color(0xFF9E0022))
                )
                drawPath(leftHorn, brush = hornBrush)
                drawPath(rightHorn, brush = hornBrush)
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
        List(56) {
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
            anim.animateTo(1f, tween(3200, easing = LinearEasing))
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
