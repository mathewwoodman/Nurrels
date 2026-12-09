package com.nurrels.game.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.nurrels.game.ui.components.ConfettiOverlay
import com.nurrels.game.ui.components.CountdownTimerBadge
import com.nurrels.game.ui.components.LiveMicWaveform
import com.nurrels.game.ui.components.NeonActionButton
import com.nurrels.game.ui.components.NeonBackground
import com.nurrels.game.ui.components.ScoreboardBar
import com.nurrels.game.ui.components.SpriteSheetAnimation
import com.nurrels.game.ui.components.TopicTickerWheel
import com.nurrels.game.ui.components.TumblingNeonDice
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.FreeForAllStyle
import com.nurrels.game.viewmodel.GameMode
import com.nurrels.game.viewmodel.GameUiState
import com.nurrels.game.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

// -----------------------------------------------------------------------------
// SCREEN 1: SWIPE-UP TOPIC TICKER WHEEL (AUTO-ADVANCES TO DICE ROLL!)
// -----------------------------------------------------------------------------
@Composable
fun TopicWheelScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    var spinTrigger by remember { mutableIntStateOf(0) }
    val activeAccent = if (state.mode == GameMode.ONE_ON_ONE_COOP) NurrelsColors.Cyan else state.currentTeam.color

    NeonBackground(accentColor = activeAccent, secondaryAccent = NurrelsColors.Purple) {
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
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = activeAccent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, activeAccent)
                    ) {
                        val turnBanner = when (state.mode) {
                            GameMode.ONE_ON_ONE_COOP -> "${state.currentSpeakerName.uppercase()} SPEAKS • ${state.currentGuesserName.uppercase()} GUESSES"
                            GameMode.ONE_ON_ONE_VS -> "${state.currentSpeakerName.uppercase()}'S TURN • ROUND ${state.roundNumber}"
                            else -> "${state.currentTeam.name.uppercase()}'S TURN • ROUND ${state.roundNumber}"
                        }
                        Text(
                            text = turnBanner,
                            color = activeAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.1.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Swipe Up for a Topic!",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Flick upwards — moves straight to the dice roll",
                        color = NurrelsColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }

                TopicTickerWheel(
                    categories = WordBank.categories,
                    onTick = { pitch -> viewModel.soundEffects.playWheelTick(pitch) },
                    onLanded = { cat -> viewModel.onTopicLanded(cat) },
                    spinTriggerCount = spinTrigger
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .padding(bottom = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val landed = state.selectedCategory
                    if (landed != null) {
                        androidx.compose.animation.AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = landed.accentColor.copy(alpha = 0.2f),
                                border = BorderStroke(2.dp, landed.accentColor)
                            ) {
                                Text(
                                    text = "${landed.emoji}  ${landed.name.uppercase()}!  Rolling dice...",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                )
                            }
                        }
                    } else {
                        NeonActionButton(
                            text = "SPIN THE WHEEL!",
                            onClick = { spinTrigger++ },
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
// SCREEN 2: SHAKE TO ROLL 1-6 WORD DICE (GOLDEN 1 & FLAMING DEVIL 6 + BOLD HIDE SCREEN!)
// -----------------------------------------------------------------------------
@Composable
fun DiceRollScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val category = state.selectedCategory ?: WordBank.categories.first()
    var isRolling by remember { mutableStateOf(false) }
    var displayFace by remember { mutableIntStateOf(3) }

    fun triggerDiceRoll() {
        if (isRolling || state.rolledWordCount != null) return
        isRolling = true
        scope.launch {
            val steps = 15
            for (i in 0 until steps) {
                displayFace = Random.nextInt(1, 7)
                viewModel.soundEffects.playDiceClack()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(52L + i * 10L)
            }
            val finalWords = Random.nextInt(1, 7)
            displayFace = finalWords
            isRolling = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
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
        6 -> Color(0xFFFF2A54)
        else -> category.accentColor
    }

    NeonBackground(accentColor = bgAccent, secondaryAccent = category.secondaryColor) {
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
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = category.accentColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.5.dp, category.accentColor)
                    ) {
                        Text(
                            text = "${category.emoji}  ${category.name.uppercase()}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    val headline = when (rolled) {
                        null -> "Shake Your Phone!"
                        1 -> "😇 BLESSED ROLL: 1 WORD!"
                        6 -> "😈 CURSED ROLL: 6 WORDS!"
                        else -> "$rolled WORDS!"
                    }
                    val headlineColor = when (rolled) {
                        1 -> Color(0xFFFFE066)
                        6 -> Color(0xFFFF4D6D)
                        else -> Color.White
                    }
                    Text(
                        text = headline,
                        color = headlineColor,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = when (rolled) {
                            null -> "Roll 1–6 words — pray for a 1, fear the flaming 6!"
                            1 -> "Golden luck from above! Just one word to backwards-slur."
                            6 -> "Maximum chaos! Good luck speaking 6 words backwards!"
                            else -> "${state.currentSpeakerName}, grab the phone!"
                        },
                        color = NurrelsColors.TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }

                TumblingNeonDice(
                    displayFace = rolled ?: displayFace,
                    isRolling = isRolling,
                    isFinalResult = rolled != null,
                    accentColor = category.accentColor,
                    onTapRoll = { triggerDiceRoll() }
                )

                // BIG BOLD "HIDE SCREEN" GATE once dice lands!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (rolled != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.proceedToPromptAndRecord() },
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFFFF2A54).copy(alpha = 0.22f),
                            border = BorderStroke(3.dp, Color(0xFFFF2A54))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFFF2A54), Color(0xFFFF6B00))
                                        )
                                    )
                                    .padding(vertical = 18.dp, horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "HIDE SCREEN!",
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.2.sp
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${state.currentSpeakerName.uppercase()} ONLY — TAP TO REVEAL PHRASE",
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = category.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isRolling) "ROLLING..." else "SHAKE PHONE OR TAP BUTTON",
                                color = category.accentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp
                            )
                        }
                        NeonActionButton(
                            text = if (isRolling) "ROLLING DICE..." else "TAP TO ROLL DICE",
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
// SCREEN 3: MERGED PROMPT + HOLD-TO-RECORD SCREEN (ULTRA-MINIMAL, ZERO EXTRA CLICKS!)
// -----------------------------------------------------------------------------
@Composable
fun PromptAndRecordScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val accent = state.selectedCategory?.accentColor ?: NurrelsColors.Magenta

    NeonBackground(accentColor = accent, secondaryAccent = NurrelsColors.Coral) {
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
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top: Secret Phrase Card + Randomized AI Voice badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.selectedCategory?.let { cat ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = cat.accentColor.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, cat.accentColor)
                            ) {
                                Text(
                                    text = "${cat.emoji} ${cat.name.uppercase()}",
                                    color = cat.accentColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        if (state.activeVoiceLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NurrelsColors.SurfaceElevated,
                                border = BorderStroke(1.dp, NurrelsColors.CardBorder)
                            ) {
                                Text(
                                    text = "🎙️ ${state.activeVoiceLabel}",
                                    color = NurrelsColors.Gold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = NurrelsColors.Surface,
                        border = BorderStroke(2.dp, accent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.secretPhrase.ifBlank { "Your Secret Recording" },
                                color = Color.White,
                                fontSize = if (state.secretPhrase.length > 26) 22.sp else 28.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                lineHeight = 32.sp
                            )
                        }
                    }
                }

                // Middle: Play In Reverse Card ONLY (with compact 0.75x / 1.0x speed pill)
                if (state.isSynthesizing) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NurrelsColors.Magenta)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Generating AI Voice & Reversing...",
                            color = NurrelsColors.TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (state.synthError != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NurrelsColors.Coral.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, NurrelsColors.Coral),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(state.synthError, color = NurrelsColors.Coral, textAlign = TextAlign.Center)
                            TextButton(onClick = { viewModel.retrySynthesis() }) {
                                Text("RETRY", color = Color.White, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "LISTEN IN REVERSE",
                                color = NurrelsColors.Magenta,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SpeedPill("0.75x", state.playbackSpeed < 0.9f) {
                                    viewModel.setPlaybackSpeed(0.75f)
                                }
                                SpeedPill("1.0x", state.playbackSpeed >= 0.9f) {
                                    viewModel.setPlaybackSpeed(1.0f)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        AudioPlayCard(
                            title = "PLAY IN REVERSE",
                            subtitle = "Tap to hear the backwards sound",
                            isPlaying = state.playingTag == "prompt_rev",
                            progress = if (state.playingTag == "prompt_rev") state.playbackProgress else 0f,
                            waveform = state.promptReverseWave,
                            accentColor = NurrelsColors.Magenta,
                            icon = Icons.Rounded.FastRewind,
                            onClick = { viewModel.togglePlayPromptReverse() }
                        )
                    }
                }

                // Bottom: Giant HOLD TO RECORD button — releasing automatically jumps to Guess screen!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.isRecording) {
                        LiveMicWaveform(
                            bars = state.liveWaveBars,
                            color = NurrelsColors.Coral,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                    }

                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .shadow(
                                elevation = if (state.isRecording) 30.dp else 14.dp,
                                shape = CircleShape,
                                ambientColor = NurrelsColors.Coral,
                                spotColor = NurrelsColors.Coral
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    if (state.isRecording) listOf(Color(0xFFFF1E4D), Color(0xFFB50026))
                                    else listOf(NurrelsColors.Coral, NurrelsColors.Magenta)
                                )
                            )
                            .border(
                                width = if (state.isRecording) 5.dp else 3.dp,
                                color = Color.White.copy(alpha = if (state.isRecording) 0.7f else 0.25f),
                                shape = CircleShape
                            )
                            .pointerInput(state.isSynthesizing, state.isProcessingRecording) {
                                if (state.isSynthesizing || state.isProcessingRecording) return@pointerInput
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    var startedHere = false
                                    onEnsureMicPermission {
                                        startedHere = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.startHoldRecordBackwards()
                                    }
                                    waitForUpOrCancellation()
                                    if (startedHere) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.releaseHoldRecordBackwards()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isProcessingRecording) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Hold to Record",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = when {
                            state.isProcessingRecording -> "FLIPPING AUDIO..."
                            state.isRecording -> "● RECORDING (${String.format("%.1fs", state.recordingElapsedMs / 1000f)}) — RELEASE WHEN DONE!"
                            else -> "HOLD TO RECORD — RELEASE TO SEND TO GUESSER"
                        },
                        color = if (state.isRecording) NurrelsColors.Coral else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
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
// SCREEN 4: TEAM GUESS (30s TOP-RIGHT TIMER + TYPE YOUR ANSWER ONLY!)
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

    val isDirectReverse = state.mode == GameMode.FREE_FOR_ALL &&
        state.ffaStyle == FreeForAllStyle.DIRECT_REVERSE
    val isPlayingTeamClip = state.playingTag == "team_flipped"

    NeonBackground(
        accentColor = if (state.timerRunning && state.timerSecondsLeft <= 5) Color(0xFFFF2A54) else NurrelsColors.Cyan,
        secondaryAccent = NurrelsColors.Gold
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            ScoreboardBar(
                mode = state.mode,
                teams = state.teams,
                currentTeamIndex = state.currentTeamIndex,
                targetScore = state.targetScore,
                coopScore = state.coopScore,
                streakCount = state.streakCount,
                trailingContent = {
                    CountdownTimerBadge(
                        secondsLeft = state.timerSecondsLeft,
                        isRunning = state.timerRunning
                    )
                },
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NurrelsColors.Gold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, NurrelsColors.Gold)
                ) {
                    Text(
                        text = "PASS TO ${state.currentGuesserName.uppercase()} — CRACK THE SLUR!",
                        color = NurrelsColors.Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                state.selectedCategory?.let { cat ->
                    Text(
                        text = "${cat.emoji} ${cat.name.uppercase()}",
                        color = cat.accentColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(8.dp))
                }

                if (state.hasKnownPhraseText && state.secretPhrase.isNotBlank()) {
                    val words = state.secretPhrase.trim().split(Regex("\\s+"))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        words.forEach { w ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NurrelsColors.SurfaceElevated,
                                border = BorderStroke(1.dp, NurrelsColors.CardBorder)
                            ) {
                                Text(
                                    text = "●".repeat(w.length.coerceIn(3, 9)),
                                    color = NurrelsColors.TextMuted,
                                    fontSize = 12.sp,
                                    letterSpacing = 2.sp,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${words.size} ${if (words.size == 1) "word" else "words"}",
                        color = NurrelsColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Speed toggle + Play Flipped Audio Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (!state.timerRunning) "TAP PLAY TO START 30s CLOCK" else "REPLAY AS MUCH AS YOU NEED",
                        color = if (!state.timerRunning) NurrelsColors.Gold else NurrelsColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SpeedPill("0.75x", state.playbackSpeed < 0.9f) {
                            viewModel.setPlaybackSpeed(0.75f)
                        }
                        SpeedPill("1.0x", state.playbackSpeed >= 0.9f) {
                            viewModel.setPlaybackSpeed(1.0f)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                AudioPlayCard(
                    title = if (isDirectReverse) "PLAY REVERSED AUDIO" else "PLAY AUDIO (FORWARDS!)",
                    subtitle = if (isDirectReverse) {
                        "Decode the reversed clip before time runs out!"
                    } else {
                        "Backwards recording flipped forwards — tap to listen!"
                    },
                    isPlaying = isPlayingTeamClip,
                    progress = if (isPlayingTeamClip) state.playbackProgress else 0f,
                    waveform = state.recordedAudio?.flippedWaveform.orEmpty(),
                    accentColor = NurrelsColors.Cyan,
                    icon = Icons.Rounded.PlayArrow,
                    onClick = { viewModel.togglePlayFlippedForTeam() }
                )

                Spacer(Modifier.height(18.dp))

                // TYPE YOUR ANSWER BOX
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    shape = RoundedCornerShape(22.dp),
                    color = NurrelsColors.Surface,
                    border = BorderStroke(1.5.dp, NurrelsColors.Cyan.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TYPE YOUR ANSWER",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.1.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = typedGuess,
                            onValueChange = { typedGuess = it },
                            placeholder = { Text("Type what you heard...", color = NurrelsColors.TextMuted) },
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
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NurrelsColors.Cyan,
                                unfocusedBorderColor = NurrelsColors.CardBorder,
                                focusedContainerColor = NurrelsColors.SurfaceElevated,
                                unfocusedContainerColor = NurrelsColors.SurfaceElevated
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        NeonActionButton(
                            text = "SUBMIT GUESS",
                            enabled = typedGuess.isNotBlank(),
                            onClick = {
                                viewModel.submitTypedGuess(typedGuess)
                                typedGuess = ""
                            },
                            gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8)),
                            height = 52.dp
                        )

                        state.lastGuessFeedback?.let { msg ->
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = msg,
                                color = NurrelsColors.Coral,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // If unlabeled FFA spoken clip, show Got It / Nope; otherwise show subtle Give Up link
                if (!state.hasKnownPhraseText) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.judgeRoundManually(won = true) },
                            shape = RoundedCornerShape(14.dp),
                            color = NurrelsColors.Lime.copy(alpha = 0.16f),
                            border = BorderStroke(1.5.dp, NurrelsColors.Lime)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Check, null, tint = NurrelsColors.Lime, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("GOT IT!", color = NurrelsColors.Lime, fontWeight = FontWeight.Black)
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.judgeRoundManually(won = false) },
                            shape = RoundedCornerShape(14.dp),
                            color = NurrelsColors.Coral.copy(alpha = 0.14f),
                            border = BorderStroke(1.5.dp, NurrelsColors.Coral)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Close, null, tint = NurrelsColors.Coral, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("NOPE", color = NurrelsColors.Coral, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                } else {
                    TextButton(onClick = { viewModel.giveUpRound() }) {
                        Text(
                            text = "Stumped? Give Up & Reveal Answer",
                            color = NurrelsColors.TextMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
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

                Text(
                    text = when {
                        state.lastRoundWon -> "🎉 NAILED IT! +1 POINT!"
                        state.timedOut -> "⏰ TIME'S UP!"
                        else -> "💀 NO POINT!"
                    },
                    color = accent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = state.secretPhrase.ifBlank { "ROUND COMPLETE" }.uppercase(),
                    color = Color.White,
                    fontSize = when {
                        state.secretPhrase.length > 28 -> 34.sp
                        state.secretPhrase.length > 16 -> 44.sp
                        else -> 54.sp
                    },
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 56.sp
                )

                Spacer(Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.solveTimeSec?.let { secs ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NurrelsColors.Cyan.copy(alpha = 0.22f),
                            border = BorderStroke(1.5.dp, NurrelsColors.Cyan)
                        ) {
                            Text(
                                text = "⚡ Cracked in ${String.format("%.1fs", secs)}",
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
                                text = "🔥 ${state.streakCount} STREAK!",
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
// SCREEN 6: COMEDY REPLAY (HUGE BOLD ANSWER + 2 IDENTICAL BOXES + HOW IT SHOULD HAVE SOUNDED!)
// -----------------------------------------------------------------------------
@Composable
fun ComedyReplayScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val context = LocalContext.current
    val isPlayingRaw = state.playingTag == "comedy_raw"
    val isPlayingFlipped = state.playingTag == "team_flipped"
    val isPlayingOriginal = state.playingTag == "original_fwd"
    val isDirectReverse = state.mode == GameMode.FREE_FOR_ALL &&
        state.ffaStyle == FreeForAllStyle.DIRECT_REVERSE

    val resultColor = if (state.lastRoundWon) NurrelsColors.Lime else Color(0xFFFF4D6D)

    NeonBackground(
        accentColor = if (state.lastRoundWon) NurrelsColors.Lime else NurrelsColors.Magenta,
        secondaryAccent = NurrelsColors.Gold
    ) {
        if (state.lastRoundWon) {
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
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // HUGE PROMINENT BOLD ANSWER HERO AT THE TOP WITH ANIMATED MASCOT
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = resultColor.copy(alpha = 0.16f),
                    border = BorderStroke(2.5.dp, resultColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SpriteSheetAnimation(
                            drawableRes = if (state.lastRoundWon) R.drawable.sprite_correct else R.drawable.sprite_incorrect,
                            columns = 4,
                            rows = 4,
                            fps = 9,
                            loop = true,
                            modifier = Modifier.size(96.dp)
                        )

                        Text(
                            text = when {
                                state.lastRoundWon -> "🎉 CORRECT! +1 POINT"
                                state.timedOut -> "⏰ TIME'S UP • 0 POINTS"
                                else -> "💀 MISSED • 0 POINTS"
                            },
                            color = resultColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp
                        )

                        if (state.secretPhrase.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = state.secretPhrase.uppercase(),
                                color = Color.White,
                                fontSize = when {
                                    state.secretPhrase.length > 26 -> 26.sp
                                    state.secretPhrase.length > 16 -> 32.sp
                                    else -> 38.sp
                                },
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                lineHeight = 42.sp
                            )
                        }

                        if (state.solveTimeSec != null || state.streakCount >= 2) {
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.solveTimeSec?.let { secs ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = NurrelsColors.Surface.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = "⚡ ${String.format("%.1fs", secs)}",
                                            color = NurrelsColors.Cyan,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (state.streakCount >= 2) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = NurrelsColors.Surface.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = "🔥 ${state.streakCount} IN A ROW",
                                            color = NurrelsColors.Gold,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "THE REPLAY SHOWDOWN 😂",
                    color = NurrelsColors.Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.4.sp
                )

                Spacer(Modifier.height(10.dp))

                // TWO IDENTICALLY-SIZED SIDE-BY-SIDE AUDIO BOXES!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EqualReplayTile(
                        title = if (isDirectReverse) "ORIGINAL" else "THE SLUR",
                        subtitle = if (isDirectReverse) "Un-reversed clip" else "Raw gibberish 😂",
                        isPlaying = isPlayingRaw,
                        progress = if (isPlayingRaw) state.playbackProgress else 0f,
                        waveform = state.recordedAudio?.rawWaveform.orEmpty(),
                        accentColor = NurrelsColors.Gold,
                        icon = Icons.Rounded.PlayArrow,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.togglePlayRawSlur() }
                    )

                    EqualReplayTile(
                        title = if (isDirectReverse) "REVERSED" else "FLIPPED",
                        subtitle = if (isDirectReverse) "What you heard" else "Played forwards",
                        isPlaying = isPlayingFlipped,
                        progress = if (isPlayingFlipped) state.playbackProgress else 0f,
                        waveform = state.recordedAudio?.flippedWaveform.orEmpty(),
                        accentColor = NurrelsColors.Cyan,
                        icon = Icons.Rounded.Refresh,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.togglePlayFlippedForTeam() }
                    )
                }

                Spacer(Modifier.height(12.dp))

                // HOW IT SHOULD HAVE SOUNDED (AI Original Forwards!)
                if (state.promptForwardFile != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.togglePlayOriginalForward() },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isPlayingOriginal) NurrelsColors.Purple.copy(alpha = 0.24f) else NurrelsColors.Surface,
                        border = BorderStroke(
                            width = if (isPlayingOriginal) 2.dp else 1.5.dp,
                            color = if (isPlayingOriginal) NurrelsColors.Purple else NurrelsColors.CardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(NurrelsColors.Purple),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlayingOriginal) Icons.Rounded.Stop else Icons.Rounded.RecordVoiceOver,
                                    contentDescription = "How it should have sounded",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPlayingOriginal) "PLAYING ORIGINAL..." else "HOW IT SHOULD HAVE SOUNDED",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.4.sp
                                )
                                Text(
                                    text = "Clean AI pronunciation${if (state.activeVoiceLabel.isNotBlank()) " (${state.activeVoiceLabel})" else ""}",
                                    color = NurrelsColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                TextButton(
                    onClick = {
                        val intent = viewModel.buildShareSlurIntent()
                        if (intent != null) {
                            context.startActivity(Intent.createChooser(intent, "Share SLUR Audio Clip"))
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Share, null, tint = NurrelsColors.Magenta, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Share the Raw Slur Clip",
                        color = NurrelsColors.Magenta,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(10.dp))
            }

            Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                val buttonText = when {
                    state.mode == GameMode.FREE_FOR_ALL -> "PLAY ANOTHER ROUND →"
                    state.winnerTeam != null -> "SEE THE WINNER! 🏆"
                    state.mode == GameMode.ONE_ON_ONE_COOP -> "SWAP ROLES — NEXT ROUND →"
                    else -> "NEXT TURN →"
                }
                NeonActionButton(
                    text = buttonText,
                    onClick = { viewModel.nextTurn() },
                    gradient = listOf(NurrelsColors.Cyan, NurrelsColors.Magenta),
                    textColor = Color.White
                )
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
    Surface(
        modifier = modifier
            .height(176.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = if (isPlaying) accentColor.copy(alpha = 0.2f) else NurrelsColors.Surface,
        border = BorderStroke(if (isPlaying) 2.5.dp else 1.5.dp, accentColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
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
                    imageVector = if (isPlaying) Icons.Rounded.Stop else icon,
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
// SCREEN 7: VICTORY CELEBRATION PODIUM
// -----------------------------------------------------------------------------
@Composable
fun VictoryScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val sorted = remember(state.teams) { state.teams.sortedByDescending { it.score } }
    val champ = state.winnerTeam ?: sorted.first()

    NeonBackground(accentColor = champ.color, secondaryAccent = NurrelsColors.Gold) {
        ConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(10.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SpriteSheetAnimation(
                    drawableRes = R.drawable.sprite_correct,
                    columns = 4,
                    rows = 4,
                    fps = 10,
                    loop = true,
                    modifier = Modifier.size(164.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (state.mode == GameMode.ONE_ON_ONE_COOP) "CO-OP VICTORY!" else "SLUR CHAMPIONS!",
                    color = NurrelsColors.Gold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.5.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = champ.name,
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (state.bestStreak >= 2) "Best Streak: 🔥 ${state.bestStreak} in a row!" else "Masters of the Backwards Slur!",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (state.mode == GameMode.ONE_ON_ONE_COOP) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = NurrelsColors.Surface,
                    border = BorderStroke(2.dp, NurrelsColors.Cyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("FINAL CO-OP SCORE", color = NurrelsColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(6.dp))
                        Text("${state.coopScore} POINTS", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    sorted.forEachIndexed { rank, team ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = if (rank == 0) team.color.copy(alpha = 0.2f) else NurrelsColors.Surface,
                            border = BorderStroke(
                                if (rank == 0) 2.dp else 1.dp,
                                if (rank == 0) team.color else NurrelsColors.CardBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "#${rank + 1}",
                                        color = if (rank == 0) NurrelsColors.Gold else NurrelsColors.TextMuted,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = team.name,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "${team.score} pts",
                                    color = team.color,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeonActionButton(
                    text = "PLAY REMATCH!",
                    onClick = { viewModel.rematch() },
                    gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8))
                )
                TextButton(
                    onClick = { viewModel.goHome() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Home", color = NurrelsColors.TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- Shared Small Helpers ---

@Composable
private fun SpeedPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NurrelsColors.Cyan.copy(alpha = 0.22f) else NurrelsColors.Surface,
        border = BorderStroke(1.dp, if (selected) NurrelsColors.Cyan else NurrelsColors.CardBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) NurrelsColors.Cyan else NurrelsColors.TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun AudioPlayCard(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    progress: Float,
    waveform: List<Float>,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = if (isPlaying) accentColor.copy(alpha = 0.14f) else NurrelsColors.Surface,
        border = BorderStroke(if (isPlaying) 2.dp else 1.dp, if (isPlaying) accentColor else NurrelsColors.CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else icon,
                        contentDescription = title,
                        tint = Color(0xFF0A0918),
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = subtitle,
                        color = NurrelsColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            AudioWaveformView(
                bars = waveform,
                progress = progress,
                isPlaying = isPlaying,
                activeColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            )
        }
    }
}
