package com.nurrels.game.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.R
import com.nurrels.game.ui.components.FastSpinningCassetteBackdrop
import com.nurrels.game.ui.components.LiveMicWaveform
import com.nurrels.game.ui.components.NeonActionButton
import com.nurrels.game.ui.components.NeonBackground
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.GameUiState
import com.nurrels.game.viewmodel.GameViewModel

@Composable
fun SplashScreen() {
    val pulse = rememberInfiniteTransition(label = "splashPulse")
    val scale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "splashScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF170E21)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.slur_logo),
            contentDescription = "SLUR",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(290.dp)
                .scale(scale)
        )
    }
}

@Composable
fun HomeScreen(
    onPlayOneOnOne: () -> Unit,
    onPlayCompetitive: () -> Unit,
    onPlayFreeForAll: () -> Unit,
    onHapticTap: () -> Unit = {}
) {
    var showRules by remember { mutableStateOf(false) }
    val bob = rememberInfiniteTransition(label = "mascotBob")
    val bobScale by bob.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "bobScale"
    )

    NeonBackground(
        accentColor = NurrelsColors.Cyan,
        secondaryAccent = NurrelsColors.Magenta
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // TOP HALF HERO (~48-50% of screen): HUGE Cassette Mascot + Provided Neon SLUR PNG!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mascot_plain),
                        contentDescription = "SLUR Mascot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .aspectRatio(418f / 282f)
                            .scale(bobScale)
                    )
                    Spacer(Modifier.height(6.dp))
                    Image(
                        painter = painterResource(id = R.drawable.slur_wordmark),
                        contentDescription = "SLUR",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(880f / 304f)
                    )
                }

                // BOTTOM HALF: 3 Full-Bleed Visual Mode Art Banners
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VisualModeBanner(
                        title = "1-on-1",
                        subtitle = "Two players, one phone",
                        artworkRes = R.drawable.mode_1v1,
                        accentColor = NurrelsColors.Gold,
                        onClick = onPlayOneOnOne
                    )

                    VisualModeBanner(
                        title = "Team Match",
                        subtitle = "2–4 teams head-to-head",
                        artworkRes = R.drawable.mode_teams,
                        accentColor = NurrelsColors.Cyan,
                        onClick = onPlayCompetitive
                    )

                    VisualModeBanner(
                        title = "Free Play",
                        subtitle = "Say or type anything",
                        artworkRes = R.drawable.mode_freeplay,
                        accentColor = NurrelsColors.Magenta,
                        onClick = onPlayFreeForAll
                    )
                }
            }

            // Floating top-right ? help button so hero assets fill the entire top half cleanly
            IconButton(
                onClick = {
                    onHapticTap()
                    showRules = true
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 14.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NurrelsColors.SurfaceElevated.copy(alpha = 0.78f))
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = "How to Play",
                    tint = NurrelsColors.Cyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = NurrelsColors.Surface,
            titleContentColor = Color.White,
            textContentColor = NurrelsColors.TextSecondary,
            title = { Text("How to Play", fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RuleStep("1", "Spin & Shake", "Pick a topic and roll 1–6 words.")
                    RuleStep("2", "Listen & Hold", "Hear it in reverse, then hold to mimic it backwards.")
                    RuleStep("3", "Beat the Tape", "Pass the phone and crack the flipped clip before the reel runs out.")
                    RuleStep("4", "The Slur", "Play back the raw gibberish and compare.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onHapticTap()
                    showRules = false
                }) {
                    Text("GOT IT", color = NurrelsColors.Cyan, fontWeight = FontWeight.Black)
                }
            }
        )
    }
}

@Composable
private fun VisualModeBanner(
    title: String,
    subtitle: String,
    artworkRes: Int,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(108.dp)
            .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = accentColor, spotColor = accentColor)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Smooth left-to-right scrim so typography pops crisply over the neon art
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xEC0E0A22),
                        0.48f to Color(0xC8100B26),
                        0.82f to Color(0x28100B26),
                        1.0f to Color.Transparent
                    )
                )
        )
        // Subtle neon accent rim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 22.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.3).sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = accentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun RuleStep(num: String, title: String, desc: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(NurrelsColors.Cyan.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(num, color = NurrelsColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(desc, color = NurrelsColors.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
fun OneOnOneSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = NurrelsColors.Gold, secondaryAccent = NurrelsColors.Magenta) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.goHome() },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(NurrelsColors.SurfaceElevated.copy(alpha = 0.75f))
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    "1-on-1",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StyleChip(
                        title = "🔥 Co-op",
                        desc = "Shared score & streak",
                        selected = state.oneOnOneCoopSelected,
                        accent = NurrelsColors.Cyan,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setOneOnOneCoop(true) }
                    )
                    StyleChip(
                        title = "⚔️ 1v1",
                        desc = "Head-to-head",
                        selected = !state.oneOnOneCoopSelected,
                        accent = NurrelsColors.Magenta,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setOneOnOneCoop(false) }
                    )
                }

                PlayerInputCard(
                    value = state.playerOneName,
                    placeholder = "Player 1",
                    color = NurrelsColors.Cyan,
                    onValueChange = { viewModel.updatePlayerOneName(it) }
                )
                PlayerInputCard(
                    value = state.playerTwoName,
                    placeholder = "Player 2",
                    color = NurrelsColors.Magenta,
                    onValueChange = { viewModel.updatePlayerTwoName(it) }
                )

                WinConditionSelector(
                    targetScore = state.targetScore,
                    onSelect = { viewModel.setTargetScore(it) }
                )
            }

            Spacer(Modifier.height(14.dp))

            NeonActionButton(
                text = "PLAY",
                onClick = { viewModel.startOneOnOneMatch() },
                gradient = listOf(NurrelsColors.Gold, Color(0xFFF77F00)),
                textColor = Color(0xFF1A0E00)
            )
        }
    }
}

@Composable
private fun PlayerInputCard(
    value: String,
    placeholder: String,
    color: Color,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NurrelsColors.Surface.copy(alpha = 0.85f))
            .padding(horizontal = 14.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(10.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = { Text(placeholder, color = NurrelsColors.TextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun CompetitiveSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = NurrelsColors.Cyan, secondaryAccent = NurrelsColors.Purple) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.goHome() },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(NurrelsColors.SurfaceElevated.copy(alpha = 0.75f))
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    "Team Match",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "TEAMS (${state.teams.size}/4)",
                        color = NurrelsColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                    if (state.teams.size < 4) {
                        TextButton(onClick = { viewModel.addTeam() }) {
                            Icon(Icons.Rounded.Add, null, tint = NurrelsColors.Cyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Team", color = NurrelsColors.Cyan, fontWeight = FontWeight.Black)
                        }
                    }
                }

                state.teams.forEachIndexed { idx, team ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(NurrelsColors.Surface.copy(alpha = 0.85f))
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(team.color)
                        )
                        Spacer(Modifier.width(10.dp))
                        OutlinedTextField(
                            value = team.name,
                            onValueChange = { viewModel.updateTeamName(team.id, it) },
                            singleLine = true,
                            placeholder = { Text("Team ${idx + 1}", color = NurrelsColors.TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        if (state.teams.size > 2) {
                            IconButton(onClick = { viewModel.removeTeam(team.id) }) {
                                Icon(Icons.Rounded.Close, "Remove", tint = NurrelsColors.TextMuted)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                WinConditionSelector(
                    targetScore = state.targetScore,
                    onSelect = { viewModel.setTargetScore(it) }
                )
            }

            Spacer(Modifier.height(14.dp))

            NeonActionButton(
                text = "PLAY",
                onClick = { viewModel.startCompetitiveMatch() },
                gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8))
            )
        }
    }
}

@Composable
private fun WinConditionSelector(
    targetScore: Int?,
    onSelect: (Int?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "TARGET",
            color = NurrelsColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val options = listOf(3 to "First to 3", 5 to "First to 5", null to "Endless")
            options.forEach { (target, label) ->
                val selected = targetScore == target
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(target) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) NurrelsColors.Gold.copy(alpha = 0.22f) else NurrelsColors.Surface.copy(alpha = 0.7f),
                    border = if (selected) BorderStroke(2.dp, NurrelsColors.Gold) else null
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = if (selected) NurrelsColors.Gold else NurrelsColors.TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = label,
                            color = if (selected) Color.White else NurrelsColors.TextSecondary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// FREE PLAY SETUP (UNIFIED HOLD-TO-RECORD WITH BUZZ HAPTIC, NO INSTANT REVERSE!)
// -----------------------------------------------------------------------------
@Composable
fun FreeForAllSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    var typedPhrase by remember { mutableStateOf("") }
    var optionalVoiceAnswer by remember { mutableStateOf("") }

    NeonBackground(
        accentColor = if (state.isRecording) Color(0xFFFF1E4D) else NurrelsColors.Magenta,
        secondaryAccent = NurrelsColors.Purple
    ) {
        if (state.isRecording) {
            FastSpinningCassetteBackdrop(
                isActive = true,
                reverse = true
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.goHome() },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(NurrelsColors.SurfaceElevated.copy(alpha = 0.75f))
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    "Free Play",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(Modifier.height(18.dp))

            // Clean Speak / Type switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NurrelsColors.Surface.copy(alpha = 0.8f))
                    .padding(4.dp)
            ) {
                InputTab(
                    label = "Speak",
                    icon = Icons.Rounded.Mic,
                    selected = state.ffaUseVoiceInput,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setFreeForAllInputMode(true) }
                )
                InputTab(
                    label = "Type",
                    icon = Icons.Rounded.Keyboard,
                    selected = !state.ffaUseVoiceInput,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setFreeForAllInputMode(false) }
                )
            }

            Spacer(Modifier.height(22.dp))

            if (state.ffaUseVoiceInput) {
                // Open, un-boxed canvas with the exact same giant Hold-to-Record mic + continuous buzz!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextField(
                        value = optionalVoiceAnswer,
                        onValueChange = { optionalVoiceAnswer = it },
                        placeholder = { Text("Secret answer (optional)", color = NurrelsColors.TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NurrelsColors.Cyan,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = NurrelsColors.Surface.copy(alpha = 0.85f),
                            unfocusedContainerColor = NurrelsColors.Surface.copy(alpha = 0.75f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LiveMicWaveform(
                            bars = state.liveWaveBars,
                            color = if (state.isRecording) NurrelsColors.Coral else NurrelsColors.Magenta.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                        )

                        Spacer(Modifier.height(26.dp))

                        Box(
                            modifier = Modifier
                                .size(134.dp)
                                .shadow(
                                    elevation = if (state.isRecording) 34.dp else 16.dp,
                                    shape = CircleShape,
                                    ambientColor = NurrelsColors.Magenta,
                                    spotColor = NurrelsColors.Magenta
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
                                    color = Color.White.copy(alpha = if (state.isRecording) 0.8f else 0.25f),
                                    shape = CircleShape
                                )
                                .pointerInput(state.isProcessingRecording) {
                                    if (state.isProcessingRecording) return@pointerInput
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        var startedHere = false
                                        onEnsureMicPermission {
                                            startedHere = true
                                            viewModel.startFfaVoiceRecording()
                                        }
                                        waitForUpOrCancellation()
                                        if (startedHere) {
                                            viewModel.stopFfaVoiceRecording(optionalVoiceAnswer)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.isProcessingRecording) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(36.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Hold to Record",
                                    tint = Color.White,
                                    modifier = Modifier.size(54.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = when {
                                state.isProcessingRecording -> "REVERSING..."
                                state.isRecording -> "● ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — RELEASE"
                                else -> "HOLD TO RECORD"
                            },
                            color = if (state.isRecording) NurrelsColors.Coral else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp
                        )

                        state.recordError?.let { err ->
                            Spacer(Modifier.height(8.dp))
                            Text(err, color = NurrelsColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            } else {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = typedPhrase,
                        onValueChange = { typedPhrase = it },
                        placeholder = { Text("Enter any phrase...", color = NurrelsColors.TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NurrelsColors.Cyan,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = NurrelsColors.Surface.copy(alpha = 0.85f),
                            unfocusedContainerColor = NurrelsColors.Surface.copy(alpha = 0.75f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    NeonActionButton(
                        text = if (state.isSynthesizing) "LOADING..." else "GO",
                        enabled = typedPhrase.isNotBlank() && !state.isSynthesizing,
                        onClick = { viewModel.startFfaTypedPhrase(typedPhrase) },
                        gradient = listOf(NurrelsColors.Magenta, NurrelsColors.Purple),
                        textColor = Color.White
                    )

                    state.synthError?.let { err ->
                        Text(err, color = NurrelsColors.Coral, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StyleChip(
    title: String,
    desc: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else NurrelsColors.Surface.copy(alpha = 0.7f),
        border = if (selected) BorderStroke(2.dp, accent) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                title,
                color = if (selected) Color.White else NurrelsColors.TextSecondary,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                desc,
                color = NurrelsColors.TextMuted,
                fontSize = 12.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun InputTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) NurrelsColors.SurfaceElevated else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) NurrelsColors.Cyan else NurrelsColors.TextMuted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            color = if (selected) Color.White else NurrelsColors.TextMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
