package com.nurrels.game.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.data.WordBank
import com.nurrels.game.sensors.ShakeDetector
import com.nurrels.game.ui.components.AudioWaveformView
import com.nurrels.game.ui.components.ConfettiOverlay
import com.nurrels.game.ui.components.LiveMicWaveform
import com.nurrels.game.ui.components.NeonActionButton
import com.nurrels.game.ui.components.NeonBackground
import com.nurrels.game.ui.components.ScoreboardBar
import com.nurrels.game.ui.components.TopicTickerWheel
import com.nurrels.game.ui.components.TumblingNeonDice
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.FreeForAllStyle
import com.nurrels.game.viewmodel.GameMode
import com.nurrels.game.viewmodel.GameUiState
import com.nurrels.game.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// -----------------------------------------------------------------------------
// SCREEN 1 (COMPETITIVE): SWIPE-UP TOPIC TICKER WHEEL
// -----------------------------------------------------------------------------
@Composable
fun TopicWheelScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    var spinTrigger by remember { mutableIntStateOf(0) }
    val team = state.currentTeam

    NeonBackground(accentColor = team.color, secondaryAccent = NurrelsColors.Purple) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScoreboardBar(
                teams = state.teams,
                currentTeamIndex = state.currentTeamIndex,
                targetScore = state.targetScore,
                isCompetitive = true,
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
                        color = team.color.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, team.color)
                    ) {
                        Text(
                            text = "${team.name.uppercase()}'S TURN • ROUND ${state.roundNumber}",
                            color = team.color,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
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
                        text = "Flick the ticker wheel upwards or tap Spin",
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

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val landed = state.selectedCategory
                    if (landed != null) {
                        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "TOPIC LOCKED: ${landed.emoji} ${landed.name.uppercase()}",
                                    color = landed.accentColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Spacer(Modifier.height(12.dp))
                                NeonActionButton(
                                    text = "NEXT: ROLL WORD DICE →",
                                    onClick = { viewModel.proceedToDiceRoll() },
                                    gradient = listOf(landed.accentColor, landed.secondaryColor),
                                    textColor = Color(0xFF0A0A16)
                                )
                                TextButton(onClick = { spinTrigger++ }) {
                                    Text(
                                        "Re-spin wheel",
                                        color = NurrelsColors.TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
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
// SCREEN 2 (COMPETITIVE): SHAKE PHONE TO ROLL WORD-COUNT DICE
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
    var displayFace by remember { mutableIntStateOf(2) }

    fun triggerDiceRoll() {
        if (isRolling || state.rolledWordCount != null) return
        isRolling = true
        scope.launch {
            val steps = 14
            for (i in 0 until steps) {
                displayFace = Random.nextInt(1, 5)
                viewModel.soundEffects.playDiceClack()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(55L + i * 11L)
            }
            val finalWords = Random.nextInt(1, 5)
            displayFace = finalWords
            isRolling = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.onDiceRolled(finalWords)
        }
    }

    DisposableEffect(context) {
        val detector = ShakeDetector(context) {
            triggerDiceRoll()
        }
        detector.start()
        onDispose { detector.stop() }
    }

    NeonBackground(accentColor = category.accentColor, secondaryAccent = category.secondaryColor) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScoreboardBar(
                teams = state.teams,
                currentTeamIndex = state.currentTeamIndex,
                targetScore = state.targetScore,
                isCompetitive = true,
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp, vertical = 14.dp),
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
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = if (state.rolledWordCount == null) "Shake Your Phone!" else "Rolled ${state.rolledWordCount} ${if (state.rolledWordCount == 1) "Word" else "Words"}!",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (state.rolledWordCount == null) {
                            "Shake briskly (or tap the dice) to roll how many words your phrase will have"
                        } else {
                            "Hide the screen from your team before revealing!"
                        },
                        color = NurrelsColors.TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TumblingNeonDice(
                        displayFace = state.rolledWordCount ?: displayFace,
                        isRolling = isRolling,
                        accentColor = category.accentColor,
                        onTapRoll = { triggerDiceRoll() }
                    )

                    Spacer(Modifier.height(20.dp))

                    if (state.rolledWordCount == null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = category.accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isRolling) "ROLLING..." else "SHAKE PHONE OR TAP DICE",
                                color = category.accentColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = NurrelsColors.Gold.copy(alpha = 0.16f),
                            border = BorderStroke(1.5.dp, NurrelsColors.Gold)
                        ) {
                            Text(
                                text = "${state.rolledWordCount}-WORD ${category.name.uppercase()} PHRASE READY!",
                                color = NurrelsColors.Gold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    if (state.rolledWordCount != null) {
                        NeonActionButton(
                            text = "HIDE SCREEN & REVEAL PHRASE →",
                            onClick = { viewModel.proceedToAiPrompt() },
                            gradient = listOf(NurrelsColors.Gold, Color(0xFFF77F00)),
                            textColor = Color(0xFF180E00)
                        )
                    } else {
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
// SCREEN 3: AI VOICE PROMPT (FORWARDS & IN REVERSE)
// -----------------------------------------------------------------------------
@Composable
fun AiPromptScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val accent = state.selectedCategory?.accentColor ?: NurrelsColors.Cyan

    NeonBackground(accentColor = accent, secondaryAccent = NurrelsColors.Magenta) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScoreboardBar(
                teams = state.teams,
                currentTeamIndex = state.currentTeamIndex,
                targetScore = state.targetScore,
                isCompetitive = state.mode == GameMode.COMPETITIVE,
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
                    color = NurrelsColors.Coral.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, NurrelsColors.Coral)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = NurrelsColors.Coral,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "SPEAKER ONLY — HIDE FROM YOUR TEAM!",
                            color = NurrelsColors.Coral,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Secret Phrase Reveal Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = NurrelsColors.Surface,
                    border = BorderStroke(2.dp, accent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        state.selectedCategory?.let { cat ->
                            Text(
                                text = "${cat.emoji} ${cat.name.uppercase()}",
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(Modifier.height(6.dp))
                        }

                        Text(
                            text = state.secretPhrase.ifBlank { "Your Secret Recording" },
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            lineHeight = 36.sp
                        )

                        if (state.secretPhrase.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Backwards spelling: \"${state.secretPhrase.reversed().lowercase()}\"",
                                color = NurrelsColors.TextMuted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                if (state.isSynthesizing) {
                    Column(
                        modifier = Modifier.padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = accent)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Generating AI Voice & Reversing Audio...",
                            color = NurrelsColors.TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (state.synthError != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NurrelsColors.Coral.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, NurrelsColors.Coral),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(state.synthError, color = NurrelsColors.Coral, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = { viewModel.retrySynthesis() }) {
                                Text("RETRY AI VOICE", color = Color.White, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                } else {
                    // Speed toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "LISTEN & STUDY THE REVERSE SOUND",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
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

                    Spacer(Modifier.height(10.dp))

                    // Play Forwards Card
                    AudioPlayCard(
                        title = "PLAY FORWARDS",
                        subtitle = "Hear the normal phrase",
                        isPlaying = state.playingTag == "prompt_fwd",
                        progress = if (state.playingTag == "prompt_fwd") state.playbackProgress else 0f,
                        waveform = state.promptForwardWave,
                        accentColor = NurrelsColors.Cyan,
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { viewModel.togglePlayPromptForward() }
                    )

                    Spacer(Modifier.height(12.dp))

                    // Play In Reverse Card (Star of the screen!)
                    AudioPlayCard(
                        title = "PLAY IN REVERSE",
                        subtitle = "Memorize these weird syllables!",
                        isPlaying = state.playingTag == "prompt_rev",
                        progress = if (state.playingTag == "prompt_rev") state.playbackProgress else 0f,
                        waveform = state.promptReverseWave,
                        accentColor = NurrelsColors.Magenta,
                        icon = Icons.Rounded.FastRewind,
                        onClick = { viewModel.togglePlayPromptReverse() }
                    )
                }

                Spacer(Modifier.height(22.dp))
            }

            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                NeonActionButton(
                    text = "I'M READY — RECORD BACKWARDS! 🎤",
                    enabled = !state.isSynthesizing,
                    onClick = { viewModel.proceedToRecordBackwards() },
                    gradient = listOf(NurrelsColors.Magenta, NurrelsColors.Purple),
                    textColor = Color.White
                )
            }
        }
    }
}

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
}

// -----------------------------------------------------------------------------
// SCREEN 4: RECORD YOUR BACKWARDS ATTEMPT
// -----------------------------------------------------------------------------
@Composable
fun RecordBackwardsScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    NeonBackground(accentColor = NurrelsColors.Coral, secondaryAccent = NurrelsColors.Magenta) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScoreboardBar(
                teams = state.teams,
                currentTeamIndex = state.currentTeamIndex,
                targetScore = state.targetScore,
                isCompetitive = state.mode == GameMode.COMPETITIVE,
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SAY IT IN REVERSE!",
                        color = NurrelsColors.Coral,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = state.secretPhrase.ifBlank { "Mimic Your Reversed Clip" },
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(10.dp))

                    // Mini quick-peek reverse hint button
                    if (state.promptReverseFile != null) {
                        val isPeeking = state.playingTag == "prompt_rev"
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NurrelsColors.SurfaceElevated,
                            border = BorderStroke(1.dp, NurrelsColors.Magenta.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable(enabled = !state.isRecording) {
                                viewModel.togglePlayPromptReverse()
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (isPeeking) Icons.Rounded.Stop else Icons.Rounded.FastRewind,
                                    contentDescription = null,
                                    tint = NurrelsColors.Magenta,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isPeeking) "Playing Reverse..." else "Hear Reverse Hint Again",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Live waveform + giant mic button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = NurrelsColors.Surface,
                        border = BorderStroke(
                            width = if (state.isRecording) 2.dp else 1.dp,
                            color = if (state.isRecording) NurrelsColors.Coral else NurrelsColors.CardBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (state.recordedAudio != null && !state.isRecording) {
                                AudioWaveformView(
                                    bars = state.recordedAudio.rawWaveform,
                                    progress = 1f,
                                    isPlaying = false,
                                    activeColor = NurrelsColors.Lime,
                                    inactiveColor = NurrelsColors.Lime.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(66.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "✓ Recorded ${String.format("%.1fs", state.recordedAudio.durationMs / 1000f)} — Ready to flip!",
                                    color = NurrelsColors.Lime,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            } else {
                                LiveMicWaveform(
                                    bars = state.liveWaveBars,
                                    color = if (state.isRecording) NurrelsColors.Coral else NurrelsColors.TextMuted
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (state.isRecording) {
                                        "● REC  ${String.format("%.1fs", state.recordingElapsedMs / 1000f)}"
                                    } else {
                                        "Tap the big mic and speak the backwards gibberish!"
                                    },
                                    color = if (state.isRecording) NurrelsColors.Coral else NurrelsColors.TextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(26.dp))

                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .shadow(
                                elevation = if (state.isRecording) 28.dp else 14.dp,
                                shape = CircleShape,
                                ambientColor = NurrelsColors.Coral,
                                spotColor = NurrelsColors.Coral
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    if (state.isRecording) listOf(Color(0xFFFF2A54), Color(0xFFB80028))
                                    else listOf(NurrelsColors.Coral, NurrelsColors.Magenta)
                                )
                            )
                            .border(4.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                            .clickable {
                                if (state.isRecording) {
                                    viewModel.toggleRecordBackwards()
                                } else {
                                    onEnsureMicPermission {
                                        viewModel.toggleRecordBackwards()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = "Record",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = when {
                            state.isRecording -> "TAP TO STOP"
                            state.recordedAudio != null -> "TAP MIC TO RE-RECORD"
                            else -> "TAP TO RECORD"
                        },
                        color = NurrelsColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp
                    )

                    state.recordError?.let { err ->
                        Spacer(Modifier.height(8.dp))
                        Text(err, color = NurrelsColors.Coral, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }

                Box(modifier = Modifier.padding(bottom = 16.dp)) {
                    NeonActionButton(
                        text = "LOCK IT IN — PASS TO TEAM! →",
                        enabled = state.recordedAudio != null && !state.isRecording,
                        onClick = { viewModel.lockInRecordingForTeam() },
                        gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8)),
                        textColor = Color(0xFF061B1A)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 5: TEAM GUESS (PLAYED FORWARDS + VOICE GUESSING!)
// -----------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeamGuessScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    var showTypeBox by remember { mutableStateOf(false) }
    var typedGuess by remember { mutableStateOf("") }

    val isDirectReverse = state.mode == GameMode.FREE_FOR_ALL &&
        state.ffaStyle == FreeForAllStyle.DIRECT_REVERSE
    val isPlayingTeamClip = state.playingTag == "team_flipped"

    NeonBackground(accentColor = NurrelsColors.Cyan, secondaryAccent = NurrelsColors.Gold) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScoreboardBar(
                teams = state.teams,
                currentTeamIndex = state.currentTeamIndex,
                targetScore = state.targetScore,
                isCompetitive = state.mode == GameMode.COMPETITIVE,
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
                        text = if (state.mode == GameMode.COMPETITIVE) {
                            "${state.currentTeam.name.uppercase()} — GUESS THE PHRASE!"
                        } else {
                            "TEAM'S TURN — GUESS WHAT WAS SAID!"
                        },
                        color = NurrelsColors.Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Category badge + Mystery Word Blanks (keeps phrase strictly hidden!)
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
                                    fontSize = 13.sp,
                                    letterSpacing = 2.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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

                Spacer(Modifier.height(16.dp))

                // Giant Play Flipped Audio Card
                AudioPlayCard(
                    title = if (isDirectReverse) "PLAY REVERSED AUDIO" else "PLAY AUDIO (FORWARDS!)",
                    subtitle = if (isDirectReverse) {
                        "Listen to the backwards audio and decode it!"
                    } else {
                        "Your teammate's backwards recording flipped forwards!"
                    },
                    isPlaying = isPlayingTeamClip,
                    progress = if (isPlayingTeamClip) state.playbackProgress else 0f,
                    waveform = state.recordedAudio?.flippedWaveform.orEmpty(),
                    accentColor = NurrelsColors.Cyan,
                    icon = Icons.Rounded.PlayArrow,
                    onClick = { viewModel.togglePlayFlippedForTeam() }
                )

                Spacer(Modifier.height(18.dp))

                // Voice Guess Panel
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = NurrelsColors.Surface,
                    border = BorderStroke(
                        width = if (state.isListeningForGuess) 2.dp else 1.dp,
                        color = if (state.isListeningForGuess) NurrelsColors.Magenta else NurrelsColors.CardBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (state.isListeningForGuess) "LISTENING... SHOUT YOUR GUESS!" else "SPEAK YOUR GUESS INTO THE PHONE",
                            color = if (state.isListeningForGuess) NurrelsColors.Magenta else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(14.dp))

                        NeonActionButton(
                            text = if (state.isListeningForGuess) "LISTENING... (TAP TO STOP)" else "SPEAK GUESS",
                            onClick = {
                                onEnsureMicPermission {
                                    viewModel.toggleVoiceGuess()
                                }
                            },
                            gradient = if (state.isListeningForGuess) {
                                listOf(NurrelsColors.Coral, NurrelsColors.Magenta)
                            } else {
                                listOf(NurrelsColors.Magenta, NurrelsColors.Purple)
                            },
                            textColor = Color.White,
                            leadingContent = {
                                Icon(
                                    if (state.isListeningForGuess) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        )

                        if (state.liveTranscript.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "\"${state.liveTranscript}\"",
                                color = NurrelsColors.Cyan,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }

                        state.lastGuessFeedback?.let { msg ->
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = msg,
                                color = NurrelsColors.Gold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        // Type guess toggle for noisy rooms
                        if (state.hasKnownPhraseText) {
                            TextButton(onClick = { showTypeBox = !showTypeBox }) {
                                Text(
                                    text = if (showTypeBox) "Hide keyboard" else "Noisy room? Type guess instead",
                                    color = NurrelsColors.TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (showTypeBox) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = typedGuess,
                                        onValueChange = { typedGuess = it },
                                        placeholder = { Text("Type phrase...") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedBorderColor = NurrelsColors.Cyan,
                                            unfocusedBorderColor = NurrelsColors.CardBorder
                                        )
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = NurrelsColors.Cyan,
                                        modifier = Modifier
                                            .height(54.dp)
                                            .clickable {
                                                viewModel.submitTypedGuess(typedGuess)
                                                typedGuess = ""
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("GO", color = Color(0xFF071A19), fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Host / Manual Judge controls (essential for loud parties & unlabeled FFA rounds)
                Text(
                    text = "MANUAL JUDGE / GIVE UP",
                    color = NurrelsColors.TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.judgeRoundManually(won = true) },
                        shape = RoundedCornerShape(16.dp),
                        color = NurrelsColors.Lime.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, NurrelsColors.Lime)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 13.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Check, null, tint = NurrelsColors.Lime, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("GOT IT! (+1)", color = NurrelsColors.Lime, fontWeight = FontWeight.Black, fontSize = 13.sp)
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.judgeRoundManually(won = false) },
                        shape = RoundedCornerShape(16.dp),
                        color = NurrelsColors.Coral.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, NurrelsColors.Coral)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 13.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Close, null, tint = NurrelsColors.Coral, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("NOPE (0)", color = NurrelsColors.Coral, fontWeight = FontWeight.Black, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 6: COMEDY REPLAY ("HOW YOU ACTUALLY SOUNDED!")
// -----------------------------------------------------------------------------
@Composable
fun ComedyReplayScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val context = LocalContext.current
    val isPlayingRaw = state.playingTag == "comedy_raw"
    val isPlayingFlipped = state.playingTag == "team_flipped"
    val isDirectReverse = state.mode == GameMode.FREE_FOR_ALL &&
        state.ffaStyle == FreeForAllStyle.DIRECT_REVERSE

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
                teams = state.teams,
                currentTeamIndex = state.currentTeamIndex,
                targetScore = state.targetScore,
                isCompetitive = state.mode == GameMode.COMPETITIVE,
                onHomeClick = { viewModel.goHome() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(6.dp))

                // Result Banner
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (state.lastRoundWon) {
                        NurrelsColors.Lime.copy(alpha = 0.16f)
                    } else {
                        NurrelsColors.Coral.copy(alpha = 0.16f)
                    },
                    border = BorderStroke(
                        2.dp,
                        if (state.lastRoundWon) NurrelsColors.Lime else NurrelsColors.Coral
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (state.lastRoundWon) "🎉 NAILED IT! +1 POINT!" else "💀 SO CLOSE! 0 POINTS",
                            color = if (state.lastRoundWon) NurrelsColors.Lime else NurrelsColors.Coral,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        if (state.secretPhrase.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "The phrase was: \"${state.secretPhrase}\"",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = if (isDirectReverse) "THE ORIGINAL REVEAL 😂" else "NOW HEAR HOW YOU ACTUALLY SOUNDED 😂",
                    color = NurrelsColors.Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isDirectReverse) {
                        "Here is the un-reversed original recording!"
                    } else {
                        "Your raw, un-reversed backwards slur in all its glory:"
                    },
                    color = NurrelsColors.TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(14.dp))

                // Star of the Comedy Page: Play Raw Un-Reversed Slur!
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.togglePlayRawSlur() },
                    shape = RoundedCornerShape(26.dp),
                    color = NurrelsColors.Surface,
                    border = BorderStroke(2.5.dp, NurrelsColors.Gold)
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        NurrelsColors.Gold.copy(alpha = 0.16f),
                                        NurrelsColors.Magenta.copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(NurrelsColors.Gold, Color(0xFFF77F00)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlayingRaw) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = "Play Slur",
                                tint = Color(0xFF191000),
                                modifier = Modifier.size(42.dp)
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = if (isPlayingRaw) "PLAYING THE SLUR..." else if (isDirectReverse) "PLAY ORIGINAL AUDIO" else "PLAY THE RAW SLUR!",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        AudioWaveformView(
                            bars = state.recordedAudio?.rawWaveform.orEmpty(),
                            progress = if (isPlayingRaw) state.playbackProgress else 0f,
                            isPlaying = isPlayingRaw,
                            activeColor = NurrelsColors.Gold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Compare Flipped + Share Clip row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.togglePlayFlippedForTeam() },
                        shape = RoundedCornerShape(16.dp),
                        color = NurrelsColors.SurfaceElevated,
                        border = BorderStroke(1.dp, if (isPlayingFlipped) NurrelsColors.Cyan else NurrelsColors.CardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 13.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isPlayingFlipped) Icons.Rounded.Stop else Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = NurrelsColors.Cyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPlayingFlipped) "Stop" else "Hear Flipped",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                val intent = viewModel.buildShareSlurIntent()
                                if (intent != null) {
                                    context.startActivity(Intent.createChooser(intent, "Share Nurrels Audio Clip"))
                                }
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = NurrelsColors.SurfaceElevated,
                        border = BorderStroke(1.dp, NurrelsColors.Magenta.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 13.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = null,
                                tint = NurrelsColors.Magenta,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Share Clip",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
            }

            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                val buttonText = when {
                    state.mode == GameMode.FREE_FOR_ALL -> "PLAY ANOTHER ROUND →"
                    state.winnerTeam != null -> "SEE THE WINNER! 🏆"
                    else -> "NEXT TEAM'S TURN →"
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
                Text(text = "🏆", fontSize = 72.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "CHAMPIONS!",
                    color = NurrelsColors.Gold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.5.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = champ.name,
                    color = Color.White,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Masters of the Backwards Slur!",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 15.sp
                )
            }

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
