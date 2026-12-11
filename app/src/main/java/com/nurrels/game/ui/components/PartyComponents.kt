package com.nurrels.game.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Tv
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.R
import com.nurrels.game.data.GameCategory
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.GameMode
import com.nurrels.game.viewmodel.GameUiState
import com.nurrels.game.viewmodel.Team
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Cohesive vector icon mapping for all 14 Mixtape word categories (zero raw OS emojis).
 */
fun categoryVectorIcon(categoryId: String): ImageVector = when (categoryId) {
    "sports_teams" -> Icons.Rounded.SportsSoccer
    "sports_events" -> Icons.Rounded.EmojiEvents
    "celebrities" -> Icons.Rounded.Star
    "characters" -> Icons.Rounded.AutoAwesome
    "movies" -> Icons.Rounded.Movie
    "tv_shows" -> Icons.Rounded.Tv
    "music" -> Icons.Rounded.MusicNote
    "food" -> Icons.Rounded.Restaurant
    "places" -> Icons.Rounded.Public
    "games" -> Icons.Rounded.SportsEsports
    "slang" -> Icons.Rounded.Forum
    "animals_creatures" -> Icons.Rounded.Pets
    "famous_brands" -> Icons.Rounded.Storefront
    "movie_quotes" -> Icons.Rounded.FormatQuote
    else -> Icons.Rounded.Album
}

/**
 * Cohesive vector icon mapping for all 8 Karaoke genres (zero raw OS emojis).
 */
fun karaokeGenreVectorIcon(genreId: String): ImageVector = when (genreId) {
    "pop_bangers" -> Icons.Rounded.Star
    "rock_anthems" -> Icons.Rounded.Bolt
    "pub_singalongs" -> Icons.Rounded.Groups
    "disney_musicals" -> Icons.Rounded.TheaterComedy
    "eighties_classics" -> Icons.Rounded.Radio
    "hiphop_rnb" -> Icons.Rounded.GraphicEq
    "guilty_pleasures" -> Icons.Rounded.Favorite
    "boybands_girlbands" -> Icons.AutoMirrored.Rounded.QueueMusic
    else -> Icons.Rounded.LibraryMusic
}

/**
 * Damped spring tactile press scale modifier so interactive cards and buttons physically depress on touch.
 */
fun Modifier.springPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "springPressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Single-line auto-sizing text that cleanly steps down font size instead of truncating with "...".
 */
@Composable
fun AutoSizeSingleLineText(
    text: String,
    color: Color,
    maxFontSize: TextUnit,
    minFontSize: TextUnit = 11.sp,
    fontWeight: FontWeight = FontWeight.Black,
    fontFamily: FontFamily? = null,
    fontStyle: FontStyle = FontStyle.Normal,
    letterSpacing: TextUnit = 0.5.sp,
    textAlign: TextAlign = TextAlign.Center,
    modifier: Modifier = Modifier
) {
    var fontSize by remember(text, maxFontSize) { mutableStateOf(maxFontSize) }
    var readyToDraw by remember(text, maxFontSize) { mutableStateOf(false) }

    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        fontStyle = fontStyle,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        onTextLayout = { result ->
            if (result.didOverflowWidth && fontSize > minFontSize) {
                fontSize = (fontSize.value - 1.2f).coerceAtLeast(minFontSize.value).sp
            } else {
                readyToDraw = true
            }
        },
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        }
    )
}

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
    progress: Float? = null,
    autoSizeText: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val activeGradient = if (enabled) gradient else listOf(Color(0xFF2E2A52), Color(0xFF252142))
    val activeTextColor = if (enabled) textColor else NurrelsColors.TextMuted
    val interactionSource = remember { MutableInteractionSource() }

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .springPressScale(interactionSource)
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
                if (autoSizeText) {
                    AutoSizeSingleLineText(
                        text = text,
                        color = activeTextColor,
                        maxFontSize = 16.sp,
                        minFontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                } else {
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

            if (progress != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.Black.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .background(Color.White.copy(alpha = 0.90f))
                    )
                }
            }
        }
    }
}

/**
 * Standardized top HUD bar locked to one consistent visual component across every gameplay screen.
 */
@Composable
fun GameplayTopHud(
    state: GameUiState,
    onHomeClick: () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null
) {
    ScoreboardBar(
        mode = state.mode,
        teams = state.teams,
        currentTeamIndex = if (state.isPassTheBomb && state.screen == com.nurrels.game.viewmodel.GameScreen.TEAM_GUESS) {
            state.bombGuesserTeamIndex
        } else {
            state.currentTeamIndex
        },
        targetScore = state.targetScore,
        coopScore = state.coopScore,
        streakCount = state.streakCount,
        roundNumber = state.roundNumber,
        coopTotalRounds = state.activeTotalRounds,
        trailingContent = trailingContent,
        onHomeClick = onHomeClick
    )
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
    val homeInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onHomeClick,
            interactionSource = homeInteraction,
            modifier = Modifier
                .size(42.dp)
                .springPressScale(homeInteraction, pressedScale = 0.90f)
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

            GameMode.SOLO, GameMode.COOP -> {
                val accent = if (mode == GameMode.SOLO) NurrelsColors.Gold else NurrelsColors.Cyan
                val modeName = if (mode == GameMode.SOLO) "SOLO" else "CO-OP"
                val roundText = if (coopTotalRounds != null) "ROUND $roundNumber/$coopTotalRounds" else "ROUND $roundNumber"

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NurrelsColors.Surface,
                        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AutoSizeSingleLineText(
                                text = "$modeName • $roundText • $coopScore PTS",
                                color = accent,
                                maxFontSize = 12.sp,
                                minFontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp
                            )
                            if (streakCount >= 2) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = NurrelsColors.Gold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "$streakCount",
                                        color = NurrelsColors.Gold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }

            GameMode.FREE_PLAY -> {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NurrelsColors.Surface,
                        border = BorderStroke(1.5.dp, NurrelsColors.Gold.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "FREE PLAY",
                            color = NurrelsColors.Gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            GameMode.KARAOKE, GameMode.TAPE_ROT, GameMode.BLITZ -> {
                val (label, icon, accent) = when (mode) {
                    GameMode.KARAOKE -> Triple("KARAOKE", Icons.Rounded.Mic, NurrelsColors.Magenta)
                    GameMode.TAPE_ROT -> Triple("TAPE ROT", Icons.Rounded.Album, NurrelsColors.Gold)
                    else -> Triple("60s BLITZ", Icons.Rounded.Bolt, NurrelsColors.Cyan)
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NurrelsColors.Surface,
                        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = label,
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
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
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = NurrelsColors.Gold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "$streakCount",
                        color = NurrelsColors.Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        } else {
            Spacer(Modifier.width(42.dp))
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
 * Translucent neon Walkman cassette shell with two spinning cassette reels, unwinding/feeding
 * magnetic tape, and optional live audio-reactive equalizer bars.
 */
@Composable
fun CassetteTimerDeck(
    secondsLeft: Int,
    isRunning: Boolean,
    progress: Float,
    isUrgent: Boolean,
    modifier: Modifier = Modifier
) {
    val isWarn = isRunning && secondsLeft in 6..10
    val deckTransition = rememberInfiniteTransition(label = "cassetteTimerSpin")
    val continuousAngle by deckTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isUrgent) 950 else 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reelSpinAngle"
    )
    val urgentPulse by deckTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isUrgent) 1.045f else 1.0f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "urgentDeckScale"
    )

    val borderAccent = when {
        isUrgent -> Color(0xFFFF2A54)
        isWarn -> NurrelsColors.Gold
        isRunning -> NurrelsColors.Cyan
        else -> NurrelsColors.CardBorder
    }
    val textColor = when {
        isUrgent -> Color(0xFFFF4D6D)
        isWarn -> NurrelsColors.Gold
        isRunning -> Color.White
        else -> NurrelsColors.TextSecondary
    }

    val clampedProgress = progress.coerceIn(0f, 1f)
    val reelAngle = if (isRunning) -continuousAngle else 0f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .graphicsLayer {
                scaleX = urgentPulse
                scaleY = urgentPulse
            }
            .shadow(
                elevation = if (isRunning) 18.dp else 6.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = borderAccent,
                spotColor = borderAccent
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF1F1946).copy(alpha = 0.88f),
                        Color(0xFF110D29).copy(alpha = 0.94f)
                    )
                )
            )
            .border(1.8.dp, borderAccent.copy(alpha = if (isRunning) 0.85f else 0.45f), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val centerY = h * 0.46f
            val leftCenter = Offset(w * 0.21f, centerY)
            val rightCenter = Offset(w * 0.79f, centerY)
            val maxTapeR = (h * 0.41f).coerceAtMost(w * 0.16f)
            val hubR = maxTapeR * 0.46f

            // Supply reel shrinks as magnetic tape unwinds; take-up reel grows!
            val leftTapeR = hubR + (maxTapeR - hubR) * (1f - clampedProgress * 0.88f)
            val rightTapeR = hubR + (maxTapeR - hubR) * (0.12f + clampedProgress * 0.88f)

            // Inner recessed cassette tape window
            drawRoundRect(
                color = Color(0xFF070514).copy(alpha = 0.75f),
                topLeft = Offset(w * 0.04f, h * 0.06f),
                size = Size(w * 0.92f, h * 0.76f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = borderAccent.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.04f, h * 0.06f),
                size = Size(w * 0.92f, h * 0.76f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 2f)
            )

            // Brown magnetic tape ribbon unwinding across the bottom rollers
            val bottomGuideY = h * 0.88f
            val leftGuide = Offset(w * 0.13f, bottomGuideY)
            val rightGuide = Offset(w * 0.87f, bottomGuideY)
            val tapePath = Path().apply {
                moveTo(leftCenter.x - leftTapeR * 0.85f, leftCenter.y + leftTapeR * 0.45f)
                lineTo(leftGuide.x, leftGuide.y)
                lineTo(rightGuide.x, rightGuide.y)
                lineTo(rightCenter.x + rightTapeR * 0.85f, rightCenter.y + rightTapeR * 0.45f)
            }
            drawPath(
                path = tapePath,
                color = Color(0xFF7B4B2A),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
            // Guide rollers
            for (g in listOf(leftGuide, rightGuide)) {
                drawCircle(color = Color(0xFF8E95B8), radius = 6f, center = g)
                drawCircle(color = Color(0xFF1A153A), radius = 2.5f, center = g)
            }

            // Draw both reels (tape pack + metallic sprocket hub)
            fun drawCassetteReel(center: Offset, tapeRadius: Float, accent: Color, angle: Float) {
                // Magnetic tape spool pack
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF3E2414), Color(0xFF6B3E23), Color(0xFF2B170C)),
                        center = center,
                        radius = tapeRadius
                    ),
                    radius = tapeRadius,
                    center = center
                )
                // Subtle concentric tape groove rings
                val ringCount = ((tapeRadius - hubR) / 5.5f).toInt().coerceIn(0, 6)
                for (r in 1..ringCount) {
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.25f),
                        radius = hubR + r * 5.2f,
                        center = center,
                        style = Stroke(width = 1.1f)
                    )
                }

                // Translucent neon hub rim
                drawCircle(
                    color = Color(0xFFD8E2FF).copy(alpha = 0.90f),
                    radius = hubR,
                    center = center
                )
                drawCircle(
                    color = accent.copy(alpha = 0.85f),
                    radius = hubR,
                    center = center,
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    color = Color(0xFF0D0A22),
                    radius = hubR * 0.54f,
                    center = center
                )

                // Rotating sprocket teeth + red tape-position marker
                rotate(degrees = angle, pivot = center) {
                    for (t in 0 until 6) {
                        val a = t * (PI / 3.0)
                        val sx = center.x + cos(a).toFloat() * hubR * 0.56f
                        val sy = center.y + sin(a).toFloat() * hubR * 0.56f
                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f),
                            radius = hubR * 0.12f,
                            center = Offset(sx, sy)
                        )
                    }
                    // Signature red tape marker line on the hub
                    drawLine(
                        color = Color(0xFFFF3B5C),
                        start = Offset(center.x + hubR * 0.58f, center.y),
                        end = Offset(center.x + hubR * 0.92f, center.y),
                        strokeWidth = 4.5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            drawCassetteReel(leftCenter, leftTapeR, NurrelsColors.Magenta, reelAngle)
            drawCassetteReel(rightCenter, rightTapeR, NurrelsColors.Cyan, reelAngle)
        }

        // Center LED Tape Counter Window
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0B081D).copy(alpha = 0.92f))
                .border(1.5.dp, borderAccent.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format("0:%02d", secondsLeft.coerceAtLeast(0)),
                color = textColor,
                fontSize = 30.sp,
                fontFamily = SlurDisplayFontFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            Text(
                text = if (isRunning) "TAPE UNWINDING" else "TAP PLAY TO START",
                color = borderAccent.copy(alpha = 0.85f),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
        }
    }
}

/**
 * Compact glowing countdown pill shown next to SUBMIT when the Android keyboard is open.
 */
@Composable
fun CompactTimerBadge(
    secondsLeft: Int,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val isUrgent = isRunning && secondsLeft <= 5
    val isWarn = isRunning && secondsLeft in 6..10
    val accent = when {
        isUrgent -> Color(0xFFFF2A54)
        isWarn -> NurrelsColors.Gold
        isRunning -> NurrelsColors.Cyan
        else -> NurrelsColors.CardBorder
    }

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.16f))
            .border(1.8.dp, accent, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = String.format("0:%02d", secondsLeft.coerceAtLeast(0)),
            color = if (isUrgent) Color(0xFFFF4D6D) else Color.White,
            fontSize = 20.sp,
            fontFamily = SlurDisplayFontFamily,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Black
        )
    }
}

/**
 * Translucent neon Walkman cassette deck housing a Hybrid Tap-OR-Hold record button:
 * - Quick tap (< 460ms): latches hands-free recording with a pulsing STOP icon (tap again to finish).
 * - Press & hold (>= 460ms): stops & flips immediately on release (drag off to cancel).
 */
@Composable
fun HoldToRecordButton(
    isRecording: Boolean,
    isProcessing: Boolean,
    enabled: Boolean = true,
    buttonSize: Dp = 114.dp,
    reelSize: Dp = 244.dp,
    glowColor: Color = NurrelsColors.Coral,
    liveWaveBars: List<Float> = emptyList(),
    onEnsureMicPermission: (() -> Unit) -> Unit,
    onStartRecording: () -> Unit,
    onCompleteRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onLatchedChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isDraggedOff by remember { mutableStateOf(false) }
    var isLatched by remember { mutableStateOf(false) }

    val latestIsRecording = rememberUpdatedState(isRecording)
    val latestEnsurePerm = rememberUpdatedState(onEnsureMicPermission)
    val latestStart = rememberUpdatedState(onStartRecording)
    val latestComplete = rememberUpdatedState(onCompleteRecording)
    val latestCancel = rememberUpdatedState(onCancelRecording)
    val latestLatchedChange = rememberUpdatedState(onLatchedChange)

    LaunchedEffect(isRecording) {
        if (!isRecording) {
            isDraggedOff = false
            if (isLatched) {
                isLatched = false
                latestLatchedChange.value(false)
            }
        }
    }

    val spinTransition = rememberInfiniteTransition(label = "recordDeckSpin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Restart),
        label = "recordHubAngle"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isRecording && !isDraggedOff) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "micSpringScale"
    )

    val activeSpin = isRecording && !isDraggedOff
    val activeGlow = if (isDraggedOff) Color(0xFF475569) else glowColor
    val deckBorder = if (activeSpin) Color(0xFFFF2A54) else NurrelsColors.CardBorder

    val eqBars = remember(liveWaveBars, activeSpin) {
        val count = 18
        if (!activeSpin || liveWaveBars.isEmpty()) List(count) { 0.12f }
        else {
            val tail = liveWaveBars.takeLast(count)
            if (tail.size < count) List(count - tail.size) { 0.12f } + tail else tail
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height((buttonSize + 36.dp).coerceAtLeast(146.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Translucent Walkman cassette window behind the mic button with dual spinning hubs + live EQ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((buttonSize + 18.dp).coerceAtLeast(126.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF1D1844).copy(alpha = if (activeSpin) 0.92f else 0.72f),
                            Color(0xFF100D28).copy(alpha = 0.88f)
                        )
                    )
                )
                .border(
                    width = if (activeSpin) 2.dp else 1.2.dp,
                    color = deckBorder.copy(alpha = if (activeSpin) 0.90f else 0.55f),
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cy = h * 0.5f
                val leftCenter = Offset(w * 0.17f, cy)
                val rightCenter = Offset(w * 0.83f, cy)
                val tapeR = (h * 0.34f).coerceAtMost(w * 0.12f)
                val hubR = tapeR * 0.54f
                val angle = if (activeSpin) spinAngle else 0f

                // Magnetic tape feed line along bottom of cassette deck
                drawLine(
                    color = Color(0xFF7B4B2A).copy(alpha = 0.75f),
                    start = Offset(leftCenter.x, cy + tapeR * 0.85f),
                    end = Offset(rightCenter.x, cy + tapeR * 0.85f),
                    strokeWidth = 4f
                )

                // Live audio-reactive equalizer bars flanking the center mic button
                val eqBarCount = eqBars.size
                val half = eqBarCount / 2
                for (i in 0 until eqBarCount) {
                    val isRight = i >= half
                    val localIdx = if (isRight) i - half else i
                    val zoneStart = if (isRight) w * 0.65f else w * 0.25f
                    val zoneWidth = w * 0.10f
                    val step = zoneWidth / half.coerceAtLeast(1)
                    val bx = zoneStart + localIdx * step
                    val bh = (eqBars[i] * h * 0.62f).coerceIn(6f, h * 0.68f)
                    drawRoundRect(
                        color = if (activeSpin) activeGlow.copy(alpha = 0.85f) else NurrelsColors.Cyan.copy(alpha = 0.22f),
                        topLeft = Offset(bx, cy - bh / 2f),
                        size = Size((step * 0.56f).coerceAtLeast(3f), bh),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }

                fun drawMiniHub(center: Offset, accent: Color) {
                    drawCircle(
                        color = Color(0xFF3E2414),
                        radius = tapeR,
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFFD6E0FF).copy(alpha = if (activeSpin) 0.92f else 0.65f),
                        radius = hubR,
                        center = center
                    )
                    drawCircle(
                        color = accent.copy(alpha = if (activeSpin) 0.95f else 0.45f),
                        radius = hubR,
                        center = center,
                        style = Stroke(width = 2.6f)
                    )
                    drawCircle(
                        color = Color(0xFF0E0B22),
                        radius = hubR * 0.50f,
                        center = center
                    )
                    rotate(degrees = angle, pivot = center) {
                        for (t in 0 until 6) {
                            val a = t * (PI / 3.0)
                            drawCircle(
                                color = Color.White.copy(alpha = 0.88f),
                                radius = hubR * 0.13f,
                                center = Offset(
                                    center.x + cos(a).toFloat() * hubR * 0.60f,
                                    center.y + sin(a).toFloat() * hubR * 0.60f
                                )
                            )
                        }
                        drawLine(
                            color = Color(0xFFFF3B5C),
                            start = Offset(center.x + hubR * 0.58f, center.y),
                            end = Offset(center.x + hubR * 0.94f, center.y),
                            strokeWidth = 3.5f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                drawMiniHub(leftCenter, NurrelsColors.Magenta)
                drawMiniHub(rightCenter, NurrelsColors.Cyan)
            }
        }

        // Centered Circular Hybrid Tap-OR-Hold Mic Button with damped spring press
        val isLocked = !enabled && !isRecording
        Box(
            modifier = Modifier
                .size(buttonSize)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                    alpha = if (isLocked) 0.42f else 1f
                }
                .shadow(
                    elevation = if (isLocked) 0.dp else if (activeSpin) 28.dp else 14.dp,
                    shape = CircleShape,
                    ambientColor = activeGlow,
                    spotColor = activeGlow
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        when {
                            isLocked -> listOf(Color(0xFF6B7280), Color(0xFF374151))
                            isDraggedOff -> listOf(Color(0xFF475569), Color(0xFF1E293B))
                            isRecording -> listOf(Color(0xFFFF1E4D), Color(0xFFB50026))
                            else -> listOf(NurrelsColors.Coral, NurrelsColors.Magenta)
                        }
                    )
                )
                .border(
                    width = if (isRecording) 4.dp else 2.5.dp,
                    color = Color.White.copy(
                        alpha = when {
                            isDraggedOff -> 0.45f
                            isRecording -> 0.88f
                            else -> 0.30f
                        }
                    ),
                    shape = CircleShape
                )
                .pointerInput(enabled, isProcessing) {
                    if (!enabled || isProcessing) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val cancelRadius = size.width * 0.72f
                        isDraggedOff = false

                        // Case 1: Already recording (latched tap-to-record mode) -> tap stops & flips!
                        if (latestIsRecording.value) {
                            var cancelled = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                if (change == null) break
                                val outside = (change.position - center).getDistance() > cancelRadius
                                if (outside != isDraggedOff) isDraggedOff = outside
                                if (!change.pressed) {
                                    cancelled = isDraggedOff
                                    break
                                }
                            }
                            isDraggedOff = false
                            isLatched = false
                            latestLatchedChange.value(false)
                            if (cancelled) latestCancel.value() else latestComplete.value()
                            return@awaitEachGesture
                        }

                        // Case 2: Idle -> start recording; quick tap latches, hold finishes on release!
                        val downMs = System.currentTimeMillis()
                        var startedHere = false
                        latestEnsurePerm.value {
                            startedHere = true
                            latestStart.value()
                        }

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

                        val heldMs = System.currentTimeMillis() - downMs
                        isDraggedOff = false
                        if (startedHere) {
                            when {
                                cancelled -> {
                                    isLatched = false
                                    latestLatchedChange.value(false)
                                    latestCancel.value()
                                }
                                heldMs < 460L -> {
                                    // Quick tap! Latch hands-free recording so older/casual players can tap-to-stop
                                    isLatched = true
                                    latestLatchedChange.value(true)
                                }
                                else -> {
                                    isLatched = false
                                    latestLatchedChange.value(false)
                                    latestComplete.value()
                                }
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
                        modifier = Modifier.size(46.dp)
                    )
                }
                isRecording && isLatched -> {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = "Tap to Stop",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
                isLocked -> {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Play the reverse clip first",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(42.dp)
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Tap or Hold to Record",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact numbered step pill placed at the top of active gameplay screens
 * so anyone handed the phone immediately knows which step of the round they're on.
 */
@Composable
fun StepBadgePill(
    stepText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = accentColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f))
    ) {
        Text(
            text = stepText,
            color = accentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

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
        if (bars.isEmpty()) List(30) { 0.14f } else bars
    }

    val pulseTransition = rememberInfiniteTransition(label = "wavePulse")
    val pulsePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = LinearEasing),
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
            val isHead = isPlaying && abs(frac - progress) < (1.4f / count.toFloat())
            val wobble = if (isPlaying) {
                if (isHead) 1.24f else 1f + 0.16f * sin(pulsePhase + i * 0.5f)
            } else 1f
            val h = (displayBars[i] * size.height * 0.92f * wobble).coerceIn(5f, size.height)
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = when {
                    isHead -> Color.White
                    played -> activeColor
                    isPlaying -> activeColor.copy(alpha = 0.34f)
                    else -> inactiveColor
                },
                topLeft = Offset(x, centerY - h / 2f),
                size = Size(barWidth.coerceAtLeast(3f), h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }

        if (isPlaying) {
            val cursorX = (progress.coerceIn(0f, 1f) * size.width).coerceIn(2f, size.width - 2f)
            drawLine(
                color = Color.White.copy(alpha = 0.92f),
                start = Offset(cursorX, 2f),
                end = Offset(cursorX, size.height - 2f),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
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
        // 3D drum wheel: center pill scales up to 1.12x with crisp glow while neighbors tilt & recede
        for (offset in -3..3) {
            val tileIndex = centerTile + offset
            val catIdx = ((tileIndex % categories.size) + categories.size) % categories.size
            val cat = categories[catIdx]
            val distFromCenter = tileIndex - currentPos
            val absDist = abs(distFromCenter)
            val isCenter = absDist < 0.45f
            val scale = if (isCenter) {
                1.12f - absDist * 0.14f
            } else {
                (0.96f - absDist * 0.13f).coerceIn(0.62f, 0.96f)
            }
            val alpha = (1f - absDist * 0.29f).coerceIn(0.10f, 1f)
            val yOffsetDp = distFromCenter * 84f
            val blurRadius = if (absDist <= 0.55f) 0.dp else ((absDist - 0.5f) * 2.1f).coerceIn(0f, 5f).dp

            val tileShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(74.dp)
                    .graphicsLayer {
                        translationY = yOffsetDp * density
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        rotationX = (distFromCenter * -21f).coerceIn(-55f, 55f)
                        cameraDistance = 14f * density
                    }
                    .then(if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier)
                    .then(
                        if (isCenter) {
                            Modifier.shadow(
                                elevation = 18.dp,
                                shape = tileShape,
                                ambientColor = cat.accentColor,
                                spotColor = NurrelsColors.Cyan
                            )
                        } else Modifier
                    )
                    .clip(tileShape)
                    .background(
                        if (isCenter) {
                            Brush.horizontalGradient(
                                listOf(cat.accentColor.copy(alpha = 0.30f), cat.secondaryColor.copy(alpha = 0.20f))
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
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = categoryVectorIcon(cat.id),
                        contentDescription = null,
                        tint = if (isCenter) cat.accentColor else cat.accentColor.copy(alpha = 0.72f),
                        modifier = Modifier.size(if (isCenter) 26.dp else 21.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    AutoSizeSingleLineText(
                        text = cat.name.uppercase(),
                        color = if (isCenter) Color.White else NurrelsColors.TextSecondary,
                        maxFontSize = if (isCenter) 18.sp else 16.sp,
                        minFontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }

        // Soft top & bottom gradient vignettes melting the receding 3D drum into the page
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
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
                .height(86.dp)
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
 * 1-4 Translucent 3D Glassmorphic Neon Die with damped squash-and-stretch spring physics.
 * Uses cohesive 3D rendered die assets matching the cassette mascot aesthetic.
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
    val rotX = remember { Animatable(0f) }
    val scaleXAnim = remember { Animatable(1f) }
    val scaleYAnim = remember { Animatable(1f) }
    val offsetY = remember { Animatable(0f) }

    val isGoldenOne = isFinalResult && !isRolling && displayFace == 1
    val isDevilFour = isFinalResult && !isRolling && displayFace == 4

    val fxTransition = rememberInfiniteTransition(label = "diceFx")
    val fxPhase by fxTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "fxPhase"
    )
    val idleFloat by fxTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "idleFloat"
    )

    LaunchedEffect(isRolling) {
        if (isRolling) {
            launch { scaleXAnim.animateTo(1.08f, tween(120)) }
            launch { scaleYAnim.animateTo(1.08f, tween(120)) }
            launch { offsetY.animateTo(-22f, tween(140)) }
            while (isRolling) {
                launch { rotX.animateTo(rotX.value + 55f, tween(85, easing = LinearEasing)) }
                rotZ.animateTo(rotZ.value + 92f, tween(85, easing = LinearEasing))
            }
        } else {
            val snappedZ = (rotZ.value / 360f).roundToInt() * 360f
            val snappedX = (rotX.value / 360f).roundToInt() * 360f
            launch { rotZ.animateTo(snappedZ, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)) }
            launch { rotX.animateTo(snappedX, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)) }
            launch { offsetY.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)) }
            if (isFinalResult) {
                // Heavy squash-and-stretch spring bounce on landing!
                launch {
                    scaleXAnim.snapTo(1.22f)
                    scaleXAnim.animateTo(1.0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                }
                launch {
                    scaleYAnim.snapTo(0.80f)
                    scaleYAnim.animateTo(1.0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                }
            } else {
                launch { scaleXAnim.animateTo(1f, tween(180)) }
                launch { scaleYAnim.animateTo(1f, tween(180)) }
            }
        }
    }

    val auraColor by animateColorAsState(
        targetValue = when {
            isGoldenOne -> Color(0xFFFFD166)
            isDevilFour -> Color(0xFFFF2A54)
            displayFace == 2 -> NurrelsColors.Cyan
            displayFace == 3 -> NurrelsColors.Magenta
            else -> accentColor
        },
        animationSpec = tween(260),
        label = "dieAuraColor"
    )

    val dieRes = when (displayFace.coerceIn(1, 4)) {
        1 -> R.drawable.dice_face_1
        2 -> R.drawable.dice_face_2
        3 -> R.drawable.dice_face_3
        else -> R.drawable.dice_face_4
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(274.dp)
            .springPressScale(interactionSource, pressedScale = 0.94f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !isRolling && !isFinalResult
            ) { onTapRoll() },
        contentAlignment = Alignment.Center
    ) {
        // Ambient radial neon glow matching the rolled face
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shimmer = 0.78f + 0.22f * sin(fxPhase)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        auraColor.copy(alpha = if (isGoldenOne || isDevilFour) 0.55f * shimmer else 0.32f),
                        auraColor.copy(alpha = 0.12f),
                        Color.Transparent
                    )
                ),
                radius = size.width * 0.52f
            )
            if (isGoldenOne) {
                for (i in 0 until 10) {
                    val angle = fxPhase * 0.65f + i * 0.628f
                    val rad = size.width * (0.37f + 0.05f * sin(fxPhase + i))
                    drawCircle(
                        color = Color(0xFFFFF8D6).copy(alpha = 0.85f),
                        radius = 3.5f + (i % 3) * 2f,
                        center = Offset(size.width / 2f + cos(angle) * rad, size.height / 2f + sin(angle) * rad)
                    )
                }
            } else if (isDevilFour) {
                for (e in 0 until 12) {
                    val t = ((fxPhase / 6.283f) + e * 0.17f) % 1f
                    val ex = size.width / 2f + sin(e * 2.4f + t * 5f) * size.width * 0.34f
                    val ey = size.height * 0.75f - t * size.height * 0.65f
                    drawCircle(
                        color = Color(0xFFFFB703).copy(alpha = (1f - t) * 0.9f),
                        radius = 3f + (1f - t) * 3f,
                        center = Offset(ex, ey)
                    )
                }
            }
        }

        Image(
            painter = painterResource(id = dieRes),
            contentDescription = "$displayFace Words Die",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(238.dp)
                .graphicsLayer {
                    rotationZ = rotZ.value
                    rotationX = rotX.value * 0.4f
                    scaleX = scaleXAnim.value
                    scaleY = scaleYAnim.value
                    translationY = offsetY.value + if (!isRolling && !isFinalResult) idleFloat else 0f
                    cameraDistance = 12f * density
                }
        )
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
