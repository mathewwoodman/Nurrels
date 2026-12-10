package com.nurrels.game.ui.screens

import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.R
import com.nurrels.game.data.WordBank
import com.nurrels.game.sensors.ShakeDetector
import com.nurrels.game.ui.components.AudioWaveformView
import com.nurrels.game.ui.components.CenteredCassetteReel
import com.nurrels.game.ui.components.ConfettiOverlay
import com.nurrels.game.ui.components.HoldToRecordButton
import com.nurrels.game.ui.components.LiveMicWaveform
import com.nurrels.game.ui.components.NeonActionButton
import com.nurrels.game.ui.components.NeonBackground
import com.nurrels.game.ui.components.NeonSlurTimerText
import com.nurrels.game.ui.components.RecordingPulseAura
import com.nurrels.game.ui.components.ScoreboardBar
import com.nurrels.game.ui.components.SlurDisplayFontFamily
import com.nurrels.game.ui.components.SpriteSheetAnimation
import com.nurrels.game.ui.components.TopicTickerWheel
import com.nurrels.game.ui.components.TumblingNeonDice
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.GameMode
import com.nurrels.game.viewmodel.GameUiState
import com.nurrels.game.viewmodel.GameViewModel
import com.nurrels.game.viewmodel.PassReason
import com.nurrels.game.viewmodel.RoundRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun MinimalTopBar(
    onHomeClick: () -> Unit,
    centerContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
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

        if (centerContent != null) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                centerContent()
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        if (trailingContent != null) {
            trailingContent()
        } else {
            Spacer(Modifier.size(42.dp))
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 1: SWIPE-UP TOPIC TICKER WHEEL (AUTO-ADVANCES + HAPTIC TICK ON EVERY CLICK)
// -----------------------------------------------------------------------------
@Composable
fun TopicWheelScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    var spinTrigger by remember { mutableIntStateOf(0) }
    val activeAccent = when (state.mode) {
        GameMode.SOLO -> NurrelsColors.Gold
        GameMode.COOP -> NurrelsColors.Cyan
        else -> state.currentTeam.color
    }

    NeonBackground(accentColor = activeAccent, secondaryAccent = NurrelsColors.Purple) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    val turnLabel = when {
                        state.mode == GameMode.SOLO -> if (state.soloTotalRounds != null) {
                            "SOLO • ROUND ${state.roundNumber}/${state.soloTotalRounds}"
                        } else {
                            "SOLO • ROUND ${state.roundNumber}"
                        }
                        state.mode == GameMode.COOP -> if (state.coopTotalRounds != null) {
                            "CO-OP • ROUND ${state.roundNumber}/${state.coopTotalRounds}"
                        } else {
                            "CO-OP • ROUND ${state.roundNumber}"
                        }
                        state.isPassTheBomb -> "💣 ${state.currentTeam.name.uppercase()} — ARM BOMB"
                        else -> state.currentTeam.name.uppercase()
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = activeAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, activeAccent)
                    ) {
                        Text(
                            text = turnLabel,
                            color = activeAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SWIPE UP FOR A TOPIC",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontFamily = SlurDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 6.dp, start = 20.dp, end = 20.dp)
                )

                TopicTickerWheel(
                    categories = WordBank.categories,
                    onTick = { pitch ->
                        viewModel.soundEffects.playWheelTick(pitch)
                        viewModel.haptics.wheelTick(pitch)
                    },
                    onLanded = { cat -> viewModel.onTopicLanded(cat) },
                    spinTriggerCount = spinTrigger,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val landed = state.selectedCategory
                    if (landed != null) {
                        androidx.compose.animation.AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = landed.accentColor.copy(alpha = 0.22f),
                                border = BorderStroke(2.dp, landed.accentColor)
                            ) {
                                Text(
                                    text = "${landed.emoji}  ${landed.name.uppercase()}",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                                )
                            }
                        }
                    } else {
                        NeonActionButton(
                            text = "SPIN",
                            onClick = {
                                viewModel.haptics.tap()
                                spinTrigger++
                            },
                            gradient = listOf(NurrelsColors.Cyan, NurrelsColors.Magenta),
                            textColor = Color.White
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 2: SHAKE TO ROLL 1-4 WORD DICE (HAPTIC CLACK EVERY TUMBLE + SPEAKER GATE)
// -----------------------------------------------------------------------------
@Composable
fun DiceRollScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val category = state.selectedCategory ?: WordBank.categories.first()
    var isRolling by remember { mutableStateOf(false) }
    var displayFace by remember { mutableIntStateOf(3) }

    fun triggerDiceRoll() {
        if (isRolling || state.rolledWordCount != null) return
        isRolling = true
        scope.launch {
            val steps = 16
            for (i in 0 until steps) {
                displayFace = Random.nextInt(1, 5)
                viewModel.soundEffects.playDiceClack()
                viewModel.haptics.diceClack(i.toFloat() / steps.toFloat())
                delay(48L + i * 10L)
            }
            val finalWords = Random.nextInt(1, 5)
            displayFace = finalWords
            isRolling = false
            viewModel.onDiceRolled(finalWords)
        }
    }

    DisposableEffect(context) {
        val detector = ShakeDetector(context) { triggerDiceRoll() }
        detector.start()
        onDispose { detector.stop() }
    }

    val rolled = state.rolledWordCount
    val bgAccent = when (rolled) {
        1 -> Color(0xFFFFD166)
        4 -> Color(0xFFFF2A54)
        else -> category.accentColor
    }

    NeonBackground(accentColor = bgAccent, secondaryAccent = category.secondaryColor) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = category.accentColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.5.dp, category.accentColor)
                    ) {
                        Text(
                            text = "${category.emoji}  ${category.name.uppercase()}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val headline = when (rolled) {
                    null -> "SHAKE TO ROLL"
                    1 -> "1 WORD!"
                    4 -> "4 WORDS!"
                    else -> "$rolled WORDS"
                }
                val headlineColor = when (rolled) {
                    1 -> Color(0xFFFFE066)
                    4 -> Color(0xFFFF4D6D)
                    else -> Color.White
                }
                Text(
                    text = headline,
                    color = headlineColor,
                    fontSize = 36.sp,
                    fontFamily = SlurDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )

                TumblingNeonDice(
                    displayFace = rolled ?: displayFace,
                    isRolling = isRolling,
                    isFinalResult = rolled != null,
                    accentColor = category.accentColor,
                    onTapRoll = { triggerDiceRoll() }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    if (rolled != null) {
                        val isSpeakerReveal = !state.shouldHideAnswerOnPrompt
                        val btnText = when {
                            state.isPassTheBomb -> "💣 PASS THE BOMB"
                            isSpeakerReveal -> "🙈 SPEAKER ONLY — REVEAL"
                            else -> "START"
                        }
                        NeonActionButton(
                            text = btnText,
                            onClick = {
                                viewModel.haptics.tap()
                                viewModel.proceedToPromptAndRecord()
                            },
                            gradient = when {
                                state.isPassTheBomb -> listOf(NurrelsColors.Gold, NurrelsColors.Magenta)
                                isSpeakerReveal -> listOf(Color(0xFFFF4D6D), Color(0xFFFF8C42))
                                else -> listOf(category.accentColor, category.secondaryColor)
                            },
                            textColor = if (isSpeakerReveal) Color.White else Color(0xFF0A0A16),
                            height = 64.dp
                        )
                    } else {
                        NeonActionButton(
                            text = if (isRolling) "ROLLING..." else "ROLL",
                            enabled = !isRolling,
                            onClick = { triggerDiceRoll() },
                            gradient = listOf(category.accentColor, category.secondaryColor),
                            textColor = Color(0xFF0A0A16)
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 3: MERGED PROMPT + HOLD-TO-RECORD
// (TEAMS TRADITIONAL MIXTAPE: SPEAKER SEES PHRASE! ALL OTHERS: HIDDEN!)
// -----------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PromptAndRecordScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    val accent = state.selectedCategory?.accentColor ?: NurrelsColors.Magenta
    val showPhraseToSpeaker = !state.shouldHideAnswerOnPrompt && state.secretPhrase.isNotBlank()

    NeonBackground(
        accentColor = if (state.isRecording) Color(0xFFFF1E4D) else accent,
        secondaryAccent = NurrelsColors.Coral
    ) {
        RecordingPulseAura(isActive = state.isRecording)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                trailingContent = if (state.activeVoiceLabel.isNotBlank()) {
                    {
                        Text(
                            text = "🎙️ ${state.activeVoiceLabel}",
                            color = NurrelsColors.Gold.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                } else null
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .background(
                            Brush.radialGradient(
                                listOf(accent.copy(alpha = 0.22f), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (state.isPassTheBomb) {
                            Text(
                                text = "💣 ${state.bombGuesserTeam.name.uppercase()} — MIMIC THE BOMB",
                                color = NurrelsColors.Gold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.6.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                        } else if (showPhraseToSpeaker) {
                            Text(
                                text = "🙈 ${state.currentTeam.name.uppercase()} SPEAKER ONLY",
                                color = Color(0xFFFF6B81),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.8.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        state.selectedCategory?.let { cat ->
                            Text(
                                text = "${cat.emoji}  ${cat.name.uppercase()}",
                                color = cat.accentColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        if (showPhraseToSpeaker) {
                            Text(
                                text = state.secretPhrase.uppercase(),
                                color = Color.White,
                                fontSize = when {
                                    state.secretPhrase.length > 26 -> 26.sp
                                    state.secretPhrase.length > 16 -> 32.sp
                                    else -> 40.sp
                                },
                                fontFamily = SlurDisplayFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                lineHeight = 42.sp
                            )
                        } else {
                            val words = state.secretPhrase.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                            val wordCount = state.rolledWordCount ?: words.size
                            if (wordCount > 0) {
                                Text(
                                    text = if (wordCount == 1) "1 WORD" else "$wordCount WORDS",
                                    color = Color.White,
                                    fontSize = 36.sp,
                                    fontFamily = SlurDisplayFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center
                                )
                                if (words.isNotEmpty()) {
                                    Spacer(Modifier.height(12.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        words.forEach { w ->
                                            Text(
                                                text = "●".repeat(w.length.coerceIn(3, 9)),
                                                color = Color.White.copy(alpha = 0.65f),
                                                fontSize = 14.sp,
                                                letterSpacing = 2.5.sp,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.White.copy(alpha = 0.08f))
                                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "LISTEN & MIMIC",
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontFamily = SlurDisplayFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // SLEEK TRANSLUCENT PLAY REVERSE STRIP WITH INLINE SPEED TOGGLE
                if (state.isSynthesizing) {
                    Column(
                        modifier = Modifier.padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = NurrelsColors.Magenta)
                    }
                } else if (state.synthError != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(NurrelsColors.Coral.copy(alpha = 0.14f))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.synthError, color = NurrelsColors.Coral, textAlign = TextAlign.Center)
                        TextButton(onClick = { viewModel.retrySynthesis() }) {
                            Text("RETRY", color = Color.White, fontWeight = FontWeight.Black)
                        }
                    }
                } else {
                    AudioPlayCard(
                        title = "PLAY REVERSE",
                        isPlaying = state.playingTag == "prompt_rev",
                        progress = if (state.playingTag == "prompt_rev") state.playbackProgress else 0f,
                        waveform = state.promptReverseWave,
                        accentColor = NurrelsColors.Magenta,
                        icon = Icons.Rounded.FastRewind,
                        playbackSpeed = state.playbackSpeed,
                        onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                        onClick = { viewModel.togglePlayPromptReverse() }
                    )
                }

                Text(
                    text = "🎧 1. Play reverse clip   •   2. Hold mic & copy those weird sounds!",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, NurrelsColors.Magenta.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                )

                // GIANT HOLD-TO-RECORD BUTTON CENTERED DEAD-ON INSIDE THE CASSETTE REEL HUB
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.isRecording) {
                        LiveMicWaveform(
                            bars = state.liveWaveBars,
                            color = NurrelsColors.Coral,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        )
                    } else {
                        Spacer(Modifier.height(10.dp))
                    }

                    HoldToRecordButton(
                        isRecording = state.isRecording,
                        isProcessing = state.isProcessingRecording,
                        enabled = !state.isSynthesizing,
                        buttonSize = 120.dp,
                        reelSize = 244.dp,
                        glowColor = NurrelsColors.Coral,
                        onEnsureMicPermission = onEnsureMicPermission,
                        onStartRecording = { viewModel.startHoldRecordBackwards() },
                        onCompleteRecording = { viewModel.releaseHoldRecordBackwards() },
                        onCancelRecording = { viewModel.cancelActiveRecording() }
                    )

                    Text(
                        text = when {
                            state.isProcessingRecording -> "FLIPPING..."
                            state.isRecording -> "● ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — RELEASE"
                            else -> "HOLD TO RECORD"
                        },
                        color = if (state.isRecording) NurrelsColors.Coral else Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp,
                        textAlign = TextAlign.Center
                    )

                    state.recordError?.let { err ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = err,
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 3B: DEDICATED PASS-TO-NEXT-PLAYER / TEAM SCREEN (HAPTIC + CHIME HANDOFF)
// -----------------------------------------------------------------------------
@Composable
fun PassDeviceScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val targetTeam = when (state.passReason) {
        PassReason.PASS_BOMB_TO_OPPONENT -> state.bombGuesserTeam
        PassReason.NEXT_TURN_BATTLE -> state.currentTeam
        PassReason.NEXT_PLAYER_COOP -> state.currentTeam
    }
    val accent = when (state.passReason) {
        PassReason.NEXT_PLAYER_COOP -> NurrelsColors.Gold
        else -> targetTeam.color
    }
    val pulse = rememberInfiniteTransition(label = "passPulse")
    val arrowOffset by pulse.animateFloat(
        initialValue = -6f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "passArrow"
    )

    NeonBackground(accentColor = accent, secondaryAccent = NurrelsColors.Purple) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScoreboardBar(
                mode = state.mode,
                teams = state.teams,
                currentTeamIndex = if (state.passReason == PassReason.PASS_BOMB_TO_OPPONENT) state.bombGuesserTeamIndex else state.currentTeamIndex,
                targetScore = state.targetScore,
                coopScore = state.coopScore,
                streakCount = state.streakCount,
                roundNumber = state.roundNumber,
                coopTotalRounds = state.activeTotalRounds,
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(6.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.2f))
                            .border(2.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.passReason == PassReason.PASS_BOMB_TO_OPPONENT) {
                            Text("💣", fontSize = 42.sp)
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Pass phone",
                                tint = accent,
                                modifier = Modifier
                                    .size(46.dp)
                                    .offset { IntOffset(arrowOffset.roundToInt(), 0) }
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    val kicker = when (state.passReason) {
                        PassReason.NEXT_PLAYER_COOP -> "TURN OVER!"
                        PassReason.PASS_BOMB_TO_OPPONENT -> "PASS THE BOMB TO"
                        PassReason.NEXT_TURN_BATTLE -> "TURN OVER • PASS TO"
                    }
                    Text(
                        text = kicker,
                        color = accent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.2.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(10.dp))

                    val mainTitle = when (state.passReason) {
                        PassReason.NEXT_PLAYER_COOP -> "PASS TO NEXT PLAYER"
                        else -> targetTeam.name.uppercase()
                    }
                    Text(
                        text = mainTitle,
                        color = Color.White,
                        fontSize = if (mainTitle.length > 14) 32.sp else 40.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        lineHeight = 44.sp
                    )

                    if (state.passSubtitle.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = state.passSubtitle,
                            color = NurrelsColors.TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val readyLabel = when (state.passReason) {
                        PassReason.PASS_BOMB_TO_OPPONENT -> "I'M READY — LISTEN & MIMIC!"
                        else -> "I'M READY"
                    }
                    NeonActionButton(
                        text = readyLabel,
                        onClick = { viewModel.proceedFromPassDevice() },
                        gradient = listOf(accent, NurrelsColors.Magenta),
                        textColor = if (accent == NurrelsColors.Gold) Color(0xFF1A0E00) else Color.White,
                        height = 64.dp
                    )

                    if ((state.mode == GameMode.COOP || state.mode == GameMode.SOLO) && state.activeTotalRounds == null && state.roundHistory.isNotEmpty()) {
                        TextButton(onClick = { viewModel.finishCoopEarlyToSummary() }) {
                            Text(
                                text = "End Game & View Summary",
                                color = NurrelsColors.TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 4: TEAM GUESS (UNWINDING CASSETTE SPOOL WITH CENTERED NEON TIMER)
// -----------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeamGuessScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    var typedGuess by remember { mutableStateOf("") }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(state.wrongGuessShakeTrigger) {
        if (state.wrongGuessShakeTrigger > 0) {
            for (dx in listOf(-18f, 18f, -12f, 12f, -6f, 0f)) {
                shakeOffset.animateTo(dx, tween(42))
            }
        }
    }

    val isPlayingTeamClip = state.playingTag == "team_flipped"
    val isUrgent = state.timerRunning && state.timerSecondsLeft <= 5
    val unwindProgress = (30 - state.timerSecondsLeft.coerceIn(0, 30)) / 30f

    NeonBackground(
        accentColor = if (isUrgent) Color(0xFFFF2A54) else NurrelsColors.Cyan,
        secondaryAccent = NurrelsColors.Gold
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    val badgeText = when {
                        state.isPassTheBomb -> "💣 DEFUSE THE BOMB"
                        state.selectedCategory != null -> "${state.selectedCategory.emoji}  ${state.selectedCategory.name.uppercase()}"
                        else -> null
                    }
                    badgeText?.let { txt ->
                        Text(
                            text = txt,
                            color = if (state.isPassTheBomb) NurrelsColors.Gold else (state.selectedCategory?.accentColor ?: NurrelsColors.Cyan),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val guessHeadline = when {
                    state.mode == GameMode.SOLO -> "Your Guess"
                    state.mode == GameMode.COOP -> "Everyone's Guess"
                    state.isPassTheBomb -> "${state.bombGuesserTeam.name} — Defuse!"
                    else -> "${state.currentGuesserName}'s Guess"
                }
                Text(
                    text = guessHeadline.uppercase(),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontFamily = SlurDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp,
                    textAlign = TextAlign.Center
                )

                if (state.hasKnownPhraseText && state.secretPhrase.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    val words = state.secretPhrase.trim().split(Regex("\\s+"))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        words.forEach { w ->
                            Text(
                                text = "●".repeat(w.length.coerceIn(3, 9)),
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 13.sp,
                                letterSpacing = 2.5.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.07f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = when {
                        state.isPassTheBomb && !state.timerRunning ->
                            "🔄 Flipped forwards — tap Play Audio to start 0:30!"
                        state.isPassTheBomb ->
                            "💣 Crack the original phrase to defuse the bomb!"
                        !state.timerRunning ->
                            "🔄 Flipped forwards — tap Play Audio to start 0:30!"
                        else ->
                            "🔄 Flipped forwards — type your guess below!"
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                )

                Spacer(Modifier.height(10.dp))

                AudioPlayCard(
                    title = "PLAY AUDIO",
                    isPlaying = isPlayingTeamClip,
                    progress = if (isPlayingTeamClip) state.playbackProgress else 0f,
                    waveform = state.recordedAudio?.flippedWaveform.orEmpty(),
                    accentColor = NurrelsColors.Cyan,
                    icon = Icons.Rounded.PlayArrow,
                    playbackSpeed = state.playbackSpeed,
                    onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                    onClick = { viewModel.togglePlayFlippedForTeam() }
                )

                Spacer(Modifier.height(18.dp))

                if (state.hasKnownPhraseText && state.secretPhrase.isNotBlank()) {
                    // CLEAN FLOATING ANSWER INPUT (MIXTAPE / TYPED FREE PLAY)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OutlinedTextField(
                            value = typedGuess,
                            onValueChange = { typedGuess = it },
                            placeholder = { Text("Type your answer...", color = NurrelsColors.TextMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (typedGuess.isNotBlank()) {
                                        viewModel.submitTypedGuess(typedGuess)
                                        typedGuess = ""
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NurrelsColors.Cyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                                focusedContainerColor = NurrelsColors.Background.copy(alpha = 0.72f),
                                unfocusedContainerColor = NurrelsColors.Background.copy(alpha = 0.62f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        NeonActionButton(
                            text = "SUBMIT",
                            enabled = typedGuess.isNotBlank(),
                            onClick = {
                                viewModel.submitTypedGuess(typedGuess)
                                typedGuess = ""
                            },
                            gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8)),
                            height = 54.dp
                        )

                        state.lastGuessFeedback?.let { msg ->
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = msg,
                                color = NurrelsColors.Coral,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        TextButton(onClick = { viewModel.giveUpRound() }) {
                            Text(
                                text = if (state.isPassTheBomb) "Give up (💣 +1 to ${state.currentTeam.name})" else "Give up",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // SPOKEN FREESTYLE / FREE PLAY: SHOUT GUESSES ALOUD, SETTER JUDGES!
                    Text(
                        text = if (state.isPassTheBomb) {
                            "${state.currentTeam.name} judges their shout!"
                        } else {
                            "Shout your guess aloud!"
                        },
                        color = NurrelsColors.TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(NurrelsColors.Lime.copy(alpha = 0.20f))
                                .border(1.8.dp, NurrelsColors.Lime.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                                .clickable { viewModel.judgeRoundManually(won = true) }
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Check, null, tint = NurrelsColors.Lime, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("GOT IT", color = NurrelsColors.Lime, fontSize = 16.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(NurrelsColors.Coral.copy(alpha = 0.18f))
                                .border(1.8.dp, NurrelsColors.Coral.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                                .clickable { viewModel.judgeRoundManually(won = false) }
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Close, null, tint = NurrelsColors.Coral, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("NOPE", color = NurrelsColors.Coral, fontSize = 16.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // COUNTDOWN TIMER DEAD-CENTER INSIDE THE UNWINDING CASSETTE SPOOL HUB!
                CenteredCassetteReel(
                    isActive = state.timerRunning,
                    reverse = false,
                    progress = unwindProgress,
                    isUrgent = isUrgent,
                    reelSize = 264.dp,
                    visibleWhenIdle = true,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    NeonSlurTimerText(
                        secondsLeft = state.timerSecondsLeft,
                        isRunning = state.timerRunning
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 5: GIANT FULL-SCREEN 1.6s ANSWER CELEBRATION SPLASH
// -----------------------------------------------------------------------------
@Composable
fun ResultSplashScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val pop = remember { Animatable(0.75f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1.0f, tween(320))
    }

    val accent = if (state.lastRoundWon) NurrelsColors.Lime else Color(0xFFFF2A54)

    NeonBackground(accentColor = accent, secondaryAccent = NurrelsColors.Gold) {
        if (state.lastRoundWon) {
            ConfettiOverlay()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { viewModel.skipResultSplashNow() }
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                }
            ) {
                SpriteSheetAnimation(
                    drawableRes = if (state.lastRoundWon) R.drawable.sprite_correct else R.drawable.sprite_incorrect,
                    columns = 4,
                    rows = 4,
                    fps = 10,
                    loop = true,
                    modifier = Modifier.size(188.dp)
                )

                Spacer(Modifier.height(10.dp))

                val isFreePlay = state.mode == GameMode.FREE_PLAY
                val hasPhrase = state.secretPhrase.isNotBlank()
                val kickerText = when {
                    state.isPassTheBomb && state.bombWasDefused && state.bombPointsEarnedThisRound > 0 ->
                        "🛡️ DEFUSED! (${state.currentTeam.name.uppercase()} +${state.bombPointsEarnedThisRound})"
                    state.isPassTheBomb && state.bombWasDefused ->
                        "🛡️ BOMB DEFUSED! 0 PTS"
                    state.isPassTheBomb ->
                        "💣 BOOM! +${state.bombPointsEarnedThisRound.coerceAtLeast(1)} FOR ${state.currentTeam.name.uppercase()}!"
                    !hasPhrase && isFreePlay -> "FREE PLAY"
                    !hasPhrase -> state.currentGuesserName.uppercase()
                    isFreePlay && state.lastRoundWon -> "NAILED IT!"
                    state.lastRoundWon -> "NAILED IT! +1"
                    state.timedOut -> "TIME'S UP"
                    else -> "MISSED"
                }
                val bigHeadline = when {
                    hasPhrase -> state.secretPhrase.uppercase()
                    state.isPassTheBomb && state.bombWasDefused -> "DEFUSED!"
                    state.isPassTheBomb -> "BOOM!"
                    state.lastRoundWon -> "NAILED IT!"
                    state.timedOut -> "TIME'S UP!"
                    else -> "MISSED!"
                }

                Text(
                    text = kickerText,
                    color = accent,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = bigHeadline,
                    color = Color.White,
                    fontSize = when {
                        bigHeadline.length > 28 -> 34.sp
                        bigHeadline.length > 16 -> 44.sp
                        else -> 54.sp
                    },
                    fontFamily = SlurDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 56.sp
                )

                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.solveTimeSec?.let { secs ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NurrelsColors.Cyan.copy(alpha = 0.22f),
                            border = BorderStroke(1.5.dp, NurrelsColors.Cyan)
                        ) {
                            Text(
                                text = "⚡ ${String.format("%.1fs", secs)}",
                                color = NurrelsColors.Cyan,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                    if (state.streakCount >= 2) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NurrelsColors.Gold.copy(alpha = 0.22f),
                            border = BorderStroke(1.5.dp, NurrelsColors.Gold)
                        ) {
                            Text(
                                text = "🔥 ${state.streakCount} STREAK",
                                color = NurrelsColors.Gold,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 6: COMEDY REPLAY (FLOATING MASCOT HERO + BIG REVEAL ANSWER)
// -----------------------------------------------------------------------------
@Composable
fun ComedyReplayScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val context = LocalContext.current
    val isPlayingRaw = state.playingTag == "comedy_raw"
    val isPlayingFlipped = state.playingTag == "team_flipped"
    val isPlayingShouldSound = state.playingTag == "should_sound"
    val isPlayingShouldSoundFwd = state.playingTag == "should_sound_fwd"
    val isFreePlay = state.mode == GameMode.FREE_PLAY
    val usesForwardReveal = isFreePlay || state.isFreestyleBattle
    val activeTotal = state.activeTotalRounds
    val isRunFinished = (state.mode == GameMode.COOP || state.mode == GameMode.SOLO) &&
        activeTotal != null &&
        state.roundNumber >= activeTotal

    val resultColor = if (state.lastRoundWon || state.bombWasDefused) NurrelsColors.Lime else Color(0xFFFF4D6D)

    NeonBackground(
        accentColor = if (state.lastRoundWon || state.bombWasDefused) NurrelsColors.Lime else NurrelsColors.Magenta,
        secondaryAccent = NurrelsColors.Gold
    ) {
        if (state.lastRoundWon || state.bombWasDefused) {
            ConfettiOverlay()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScoreboardBar(
                mode = state.mode,
                teams = state.teams,
                currentTeamIndex = state.currentTeamIndex,
                targetScore = state.targetScore,
                coopScore = state.coopScore,
                streakCount = state.streakCount,
                roundNumber = state.roundNumber,
                coopTotalRounds = state.activeTotalRounds,
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // OPEN, FLOATING ANIMATED MASCOT + GIANT ANSWER HERO
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                listOf(resultColor.copy(alpha = 0.22f), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SpriteSheetAnimation(
                            drawableRes = if (state.lastRoundWon || state.bombWasDefused) R.drawable.sprite_correct else R.drawable.sprite_incorrect,
                            columns = 4,
                            rows = 4,
                            fps = 9,
                            loop = true,
                            modifier = Modifier.size(124.dp)
                        )

                        val hasPhrase = state.secretPhrase.isNotBlank()
                        val replayKicker = when {
                            state.isPassTheBomb && state.bombWasDefused && state.bombPointsEarnedThisRound > 0 ->
                                "🛡️ DEFUSED BY ${state.bombDefuserName.uppercase()} • ${state.currentTeam.name.uppercase()} +${state.bombPointsEarnedThisRound}"
                            state.isPassTheBomb && state.bombWasDefused ->
                                "🛡️ DEFUSED BY ${state.bombDefuserName.uppercase()} • 0 PTS"
                            state.isPassTheBomb ->
                                "💣 BOOM! +${state.bombPointsEarnedThisRound.coerceAtLeast(1)} FOR ${state.currentTeam.name.uppercase()}"
                            !hasPhrase && isFreePlay -> "FREE PLAY"
                            !hasPhrase && state.lastRoundWon -> "${state.currentGuesserName.uppercase()} • +1"
                            !hasPhrase -> state.currentGuesserName.uppercase()
                            isFreePlay && state.lastRoundWon -> "CORRECT"
                            state.lastRoundWon -> "CORRECT • +1"
                            state.timedOut -> "TIME'S UP"
                            else -> "MISSED"
                        }
                        val replayHeadline = when {
                            hasPhrase -> state.secretPhrase.uppercase()
                            state.isPassTheBomb && state.bombWasDefused -> "DEFUSED!"
                            state.isPassTheBomb -> "BOOM!"
                            state.lastRoundWon -> "NAILED IT!"
                            state.timedOut -> "TIME'S UP!"
                            else -> "MISSED!"
                        }

                        Text(
                            text = replayKicker,
                            color = resultColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = replayHeadline,
                            color = Color.White,
                            fontSize = when {
                                replayHeadline.length > 26 -> 26.sp
                                replayHeadline.length > 16 -> 34.sp
                                else -> 40.sp
                            },
                            fontFamily = SlurDisplayFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            lineHeight = 44.sp
                        )

                        if (state.solveTimeSec != null || state.streakCount >= 2) {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                state.solveTimeSec?.let { secs ->
                                    Text(
                                        text = "⚡ ${String.format("%.1fs", secs)}",
                                        color = NurrelsColors.Cyan,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                if (state.streakCount >= 2) {
                                    Text(
                                        text = "🔥 ${state.streakCount} STREAK",
                                        color = NurrelsColors.Gold,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }

                        if (!state.lastRoundWon && !state.isPassTheBomb && state.mode != GameMode.FREE_PLAY &&
                            state.hasKnownPhraseText && state.secretPhrase.isNotBlank()
                        ) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = NurrelsColors.Lime.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, NurrelsColors.Lime.copy(alpha = 0.65f)),
                                modifier = Modifier.clickable { viewModel.markHouseRuleWin() }
                            ) {
                                Text(
                                    text = "🤷 Close enough? Count It! (+1)",
                                    color = NurrelsColors.Lime,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // TWO IDENTICALLY-SIZED SIDE-BY-SIDE AUDIO TILES
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EqualReplayTile(
                        title = "THE SLUR",
                        subtitle = "Your recording",
                        isPlaying = isPlayingRaw,
                        progress = if (isPlayingRaw) state.playbackProgress else 0f,
                        waveform = state.recordedAudio?.rawWaveform.orEmpty(),
                        accentColor = NurrelsColors.Gold,
                        icon = Icons.Rounded.PlayArrow,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.togglePlayRawSlur() }
                    )

                    EqualReplayTile(
                        title = "FLIPPED",
                        subtitle = "Played forwards",
                        isPlaying = isPlayingFlipped,
                        progress = if (isPlayingFlipped) state.playbackProgress else 0f,
                        waveform = state.recordedAudio?.flippedWaveform.orEmpty(),
                        accentColor = NurrelsColors.Cyan,
                        icon = Icons.Rounded.Refresh,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.togglePlayFlippedForTeam() }
                    )
                }

                Spacer(Modifier.height(14.dp))

                if (usesForwardReveal && state.promptForwardFile != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .shadow(
                                elevation = if (isPlayingShouldSound) 22.dp else 12.dp,
                                shape = RoundedCornerShape(20.dp),
                                ambientColor = NurrelsColors.Magenta,
                                spotColor = NurrelsColors.Gold
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (isPlayingShouldSound) listOf(NurrelsColors.Magenta, NurrelsColors.Coral)
                                    else listOf(NurrelsColors.Gold, NurrelsColors.Magenta)
                                )
                            )
                            .clickable { viewModel.togglePlayHowItShouldHaveSounded() },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Reveal Answer",
                                tint = Color(0xFF0A0918),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "REVEAL ANSWER",
                                color = Color(0xFF0A0918),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                } else if (!usesForwardReveal && (state.promptReverseFile != null || state.promptForwardFile != null)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isPlayingShouldSound) NurrelsColors.Purple.copy(alpha = 0.28f)
                                    else Color.White.copy(alpha = 0.06f)
                                )
                                .border(
                                    width = if (isPlayingShouldSound) 1.5.dp else 1.dp,
                                    color = if (isPlayingShouldSound) NurrelsColors.Purple else Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable(enabled = state.promptReverseFile != null) {
                                    viewModel.togglePlayHowItShouldHaveSounded()
                                }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(NurrelsColors.Purple),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FastRewind,
                                    contentDescription = "AI Backwards",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI BACKWARDS",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Target sound",
                                    color = NurrelsColors.TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isPlayingShouldSoundFwd) NurrelsColors.Magenta.copy(alpha = 0.26f)
                                    else Color.White.copy(alpha = 0.06f)
                                )
                                .border(
                                    width = if (isPlayingShouldSoundFwd) 1.5.dp else 1.dp,
                                    color = if (isPlayingShouldSoundFwd) NurrelsColors.Magenta else Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable(enabled = state.promptForwardFile != null) {
                                    viewModel.togglePlayPromptForwardReplay()
                                }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(NurrelsColors.Magenta),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "AI Forwards",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI FORWARDS",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                                Text(
                                    text = state.activeVoiceLabel.ifBlank { "Real phrase" },
                                    color = NurrelsColors.TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        val intent = viewModel.buildShareSlurIntent()
                        if (intent != null) {
                            context.startActivity(Intent.createChooser(intent, "Share Clip"))
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Share, null, tint = NurrelsColors.Magenta, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Share Clip",
                        color = NurrelsColors.Magenta,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(8.dp))
            }

            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val buttonText = when {
                    isFreePlay -> "PLAY AGAIN"
                    isRunFinished -> "SEE RESULTS"
                    state.winnerTeam != null -> "SEE WINNER"
                    else -> "NEXT ROUND"
                }
                NeonActionButton(
                    text = buttonText,
                    onClick = { viewModel.nextTurn() },
                    gradient = listOf(NurrelsColors.Cyan, NurrelsColors.Magenta),
                    textColor = Color.White
                )

                if ((state.mode == GameMode.COOP || state.mode == GameMode.SOLO) && state.activeTotalRounds == null) {
                    TextButton(onClick = { viewModel.finishCoopEarlyToSummary() }) {
                        Text(
                            text = "End Game & View Summary",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EqualReplayTile(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    progress: Float,
    waveform: List<Float>,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(172.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    if (isPlaying) listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.08f))
                    else listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.03f))
                )
            )
            .border(
                width = if (isPlaying) 2.dp else 1.dp,
                color = if (isPlaying) accentColor else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color(0xFF0A0918),
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = NurrelsColors.TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AudioWaveformView(
                bars = waveform,
                progress = progress,
                isPlaying = isPlaying,
                activeColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 7: VICTORY, SOLO & CO-OP SUMMARY PODIUM + PLAYABLE ROUND HISTORY CHART
// -----------------------------------------------------------------------------
@Composable
fun VictoryScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val isSolo = state.mode == GameMode.SOLO
    val isCoop = state.mode == GameMode.COOP
    val isSoloOrCoop = isSolo || isCoop
    val sorted = remember(state.teams) { state.teams.sortedByDescending { it.score } }
    val champ = state.winnerTeam ?: sorted.first()
    val mascotBob = rememberInfiniteTransition(label = "victoryMascotBob")
    val mascotScale by mascotBob.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "victoryMascotScale"
    )

    NeonBackground(accentColor = champ.color, secondaryAccent = NurrelsColors.Gold) {
        ConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(10.dp))

                // Celebrating Cassette Mascot + Confetti Sprite Hero
                Box(contentAlignment = Alignment.Center) {
                    SpriteSheetAnimation(
                        drawableRes = R.drawable.sprite_correct,
                        columns = 4,
                        rows = 4,
                        fps = 10,
                        loop = true,
                        modifier = Modifier.size(166.dp)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.mascot_plain),
                        contentDescription = "Celebrating SLUR Mascot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(136.dp)
                            .aspectRatio(418f / 282f)
                            .graphicsLayer {
                                scaleX = mascotScale
                                scaleY = mascotScale
                            }
                    )
                }

                Spacer(Modifier.height(4.dp))

                if (isSoloOrCoop) {
                    val isNewRecord = if (isSolo) state.isNewSoloRecord else state.isNewCoopRecord
                    val bestScore = if (isSolo) state.soloBestScore else state.coopBestScore
                    val bestStreak = if (isSolo) state.soloBestStreak else state.coopBestStreak
                    val targetRounds = state.activeTotalRounds
                    Text(
                        text = when {
                            isNewRecord -> "🔥 NEW HIGH SCORE!"
                            isSolo -> "SOLO COMPLETE"
                            else -> "CO-OP COMPLETE"
                        },
                        color = NurrelsColors.Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    val totalRounds = state.roundHistory.size.coerceAtLeast(state.roundNumber)
                    Text(
                        text = if (targetRounds != null) "${state.coopScore} / $targetRounds" else "${state.coopScore} PTS",
                        color = Color.White,
                        fontSize = 46.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Best Score: $bestScore PTS • Best Streak: 🔥 $bestStreak ($totalRounds rounds)",
                        color = NurrelsColors.Cyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "WINNERS",
                        color = NurrelsColors.Gold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.5.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = champ.name.uppercase(),
                        color = Color.White,
                        fontSize = 36.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    if (state.bestStreak >= 2) {
                        Text(
                            text = "Best streak: 🔥 ${state.bestStreak}",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Team / Player Final Score Standings
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sorted.forEachIndexed { rank, team ->
                            val teamHits = state.roundHistory.count { it.teamId == team.id && it.won }
                            val teamMisses = state.roundHistory.count { it.teamId == team.id && !it.won }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (rank == 0) team.color.copy(alpha = 0.22f)
                                        else Color.White.copy(alpha = 0.06f)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "#${rank + 1}",
                                        color = if (rank == 0) NurrelsColors.Gold else NurrelsColors.TextMuted,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = team.name,
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        if (state.roundHistory.isNotEmpty()) {
                                            Text(
                                                text = "✓ $teamHits   ✕ $teamMisses",
                                                color = NurrelsColors.TextSecondary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${team.score}",
                                    color = team.color,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                // FULL PLAYABLE ROUND HISTORY CHART (SLUR & REWIND PLAYBACK FOR EVERY ROUND!)
                if (state.roundHistory.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ROUND RECAP",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp
                        )
                        val hits = state.roundHistory.count { it.won }
                        Text(
                            text = "✓ $hits  •  ✕ ${state.roundHistory.size - hits}",
                            color = NurrelsColors.Cyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.roundHistory.forEachIndexed { idx, rec ->
                            RoundHistoryRow(
                                index = idx,
                                record = rec,
                                playingTag = state.playingTag,
                                onPlayRaw = { viewModel.playSavedClip(rec.rawFile, "hist_raw_$idx") },
                                onPlayFlipped = { viewModel.playSavedClip(rec.flippedFile, "hist_flip_$idx") }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NeonActionButton(
                    text = "REMATCH",
                    onClick = { viewModel.rematch() },
                    gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8))
                )
                TextButton(
                    onClick = { viewModel.goHome() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Home", color = NurrelsColors.TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RoundHistoryRow(
    index: Int,
    record: RoundRecord,
    playingTag: String?,
    onPlayRaw: () -> Unit,
    onPlayFlipped: () -> Unit
) {
    val isRawPlaying = playingTag == "hist_raw_$index"
    val isFlipPlaying = playingTag == "hist_flip_$index"
    val statusColor = if (record.won) NurrelsColors.Lime else Color(0xFFFF4D6D)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, record.ownerColor.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(statusColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (record.won) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = if (record.won) "Correct" else "Missed",
                tint = statusColor,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.phrase,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = buildString {
                append(record.ownerName)
                record.solveTimeSec?.let { append(" • ${String.format("%.1fs", it)}") }
            }
            Text(
                text = meta,
                color = record.ownerColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (record.rawFile != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isRawPlaying) NurrelsColors.Gold else NurrelsColors.Gold.copy(alpha = 0.2f))
                    .clickable(onClick = onPlayRaw)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "▶ Slur",
                    color = if (isRawPlaying) Color(0xFF1A0E00) else NurrelsColors.Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        if (record.flippedFile != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isFlipPlaying) NurrelsColors.Cyan else NurrelsColors.Cyan.copy(alpha = 0.2f))
                    .clickable(onClick = onPlayFlipped)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "↻ Rewind",
                    color = if (isFlipPlaying) Color(0xFF0A0918) else NurrelsColors.Cyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun SpeedPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) NurrelsColors.Cyan.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = if (selected) NurrelsColors.Cyan else NurrelsColors.TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun AudioPlayCard(
    title: String,
    isPlaying: Boolean,
    progress: Float,
    waveform: List<Float>,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    playbackSpeed: Float? = null,
    onSpeedChange: ((Float) -> Unit)? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    if (isPlaying) listOf(accentColor.copy(alpha = 0.24f), accentColor.copy(alpha = 0.08f))
                    else listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))
                )
            )
            .border(
                width = if (isPlaying) 2.dp else 1.dp,
                color = if (isPlaying) accentColor else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color(0xFF0A0918),
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                modifier = Modifier.weight(1f)
            )
            if (playbackSpeed != null && onSpeedChange != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    SpeedPill("0.75x", playbackSpeed < 0.9f) { onSpeedChange(0.75f) }
                    SpeedPill("1.0x", playbackSpeed >= 0.9f) { onSpeedChange(1.0f) }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        AudioWaveformView(
            bars = waveform,
            progress = progress,
            isPlaying = isPlaying,
            activeColor = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        )
    }
}
