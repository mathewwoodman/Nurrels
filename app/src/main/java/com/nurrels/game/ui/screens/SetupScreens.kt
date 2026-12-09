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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.R
import com.nurrels.game.ui.components.LiveMicWaveform
import com.nurrels.game.ui.components.NeonActionButton
import com.nurrels.game.ui.components.NeonBackground
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.FreeForAllStyle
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
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.slur_logo),
                contentDescription = "SLUR Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(280.dp)
                    .scale(scale)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "SAY IT BACKWARDS. LAUGH FORWARDS.",
                color = NurrelsColors.Cyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.2.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HomeScreen(
    onPlayOneOnOne: () -> Unit,
    onPlayCompetitive: () -> Unit,
    onPlayFreeForAll: () -> Unit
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NurrelsColors.SurfaceElevated,
                    border = BorderStroke(1.dp, NurrelsColors.CardBorder),
                    modifier = Modifier.clickable { showRules = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "How to Play",
                            tint = NurrelsColors.Cyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "How to Play",
                            color = NurrelsColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Image(
                painter = painterResource(id = R.drawable.mascot_plain),
                contentDescription = "SLUR Cassette Mascot",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.56f)
                    .height(108.dp)
                    .scale(bobScale)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "SLUR",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                color = Color.White
            )

            Text(
                text = "THE BACKWARDS SPEECH PARTY GAME",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.2.sp,
                color = NurrelsColors.Cyan
            )

            Spacer(Modifier.height(22.dp))

            // Mode 1: 1-on-1 / Play Together
            ModeCard(
                badge = "2 PLAYERS • NO TEAMS NEEDED",
                title = "1-on-1",
                subtitle = "Play together for a shared hot streak, or go head-to-head to see who's the better backwards speaker!",
                accent = NurrelsColors.Gold,
                secondary = Color(0xFFF77F00),
                emoji = "⚡",
                onClick = onPlayOneOnOne
            )

            Spacer(Modifier.height(14.dp))

            // Mode 2: Team Match
            ModeCard(
                badge = "PARTY SHOWDOWN",
                title = "Team Match",
                subtitle = "2–4 teams! Spin the wheel, shake the 1–6 word dice (pray for 1, fear the flaming 6!), and race to win!",
                accent = NurrelsColors.Cyan,
                secondary = Color(0xFF00B4D8),
                emoji = "🏆",
                onClick = onPlayCompetitive
            )

            Spacer(Modifier.height(14.dp))

            // Mode 3: Free-For-All
            ModeCard(
                badge = "SAY ANYTHING",
                title = "Free-For-All",
                subtitle = "Record or type ANY wild phrase you want — play it in reverse or run the full backwards-mimic challenge!",
                accent = NurrelsColors.Magenta,
                secondary = NurrelsColors.Purple,
                emoji = "🎤",
                onClick = onPlayFreeForAll
            )

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = NurrelsColors.Surface,
            titleContentColor = Color.White,
            textContentColor = NurrelsColors.TextSecondary,
            title = { Text("How SLUR Works", fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RuleStep("1", "Spin & Shake", "Swipe up the wheel for a topic (auto-advances!), then shake your phone to roll 1–6 words. Rolling 1 brings golden luck; rolling 6 unleashes the flaming devil die!")
                    RuleStep("2", "Hide, Listen & Hold", "Hide the screen! Listen to the randomized AI accent in reverse, then HOLD to record your backwards mimic—releasing passes straight to the guesser.")
                    RuleStep("3", "30-Second Crack", "Pass the phone! Tap Play Audio to start the 30-second countdown and type your guess before the red 5-second ticks run out.")
                    RuleStep("4", "The Slur Replay", "See the giant reveal, then compare your raw gibberish slur, the flipped version, and how it SHOULD have sounded!")
                }
            },
            confirmButton = {
                TextButton(onClick = { showRules = false }) {
                    Text("LET'S GO!", color = NurrelsColors.Cyan, fontWeight = FontWeight.Black)
                }
            }
        )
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
private fun ModeCard(
    badge: String,
    title: String,
    subtitle: String,
    accent: Color,
    secondary: Color,
    emoji: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = NurrelsColors.Surface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.14f), secondary.copy(alpha = 0.04f))
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = badge,
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Text(text = emoji, fontSize = 26.sp)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = subtitle,
                color = NurrelsColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "PLAY NOW",
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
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
                        .background(NurrelsColors.SurfaceElevated)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "1-ON-1 MODE",
                        color = NurrelsColors.Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        "Two Players, One Phone",
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "CHOOSE YOUR 1-ON-1 STYLE",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StyleChip(
                        title = "🔥 Co-op Streak",
                        desc = "Play together! Swap roles each turn & rack up a shared streak.",
                        selected = state.oneOnOneCoopSelected,
                        accent = NurrelsColors.Cyan,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setOneOnOneCoop(true) }
                    )
                    StyleChip(
                        title = "⚔️ 1v1 Challenge",
                        desc = "Head-to-head! Speaker scores when their partner decodes them.",
                        selected = !state.oneOnOneCoopSelected,
                        accent = NurrelsColors.Magenta,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setOneOnOneCoop(false) }
                    )
                }

                Text(
                    "PLAYERS",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )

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
                text = "START 1-ON-1 — SPIN THE WHEEL!",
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
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NurrelsColors.Surface,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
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
                        .background(NurrelsColors.SurfaceElevated)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "TEAM MATCH",
                        color = NurrelsColors.Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        "Set Up Your Teams",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NurrelsColors.Cyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, NurrelsColors.Cyan),
                            modifier = Modifier.clickable { viewModel.addTeam() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = NurrelsColors.Cyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Team", color = NurrelsColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                state.teams.forEachIndexed { idx, team ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NurrelsColors.Surface,
                        border = BorderStroke(1.dp, team.color.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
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
                }

                Spacer(Modifier.height(6.dp))

                WinConditionSelector(
                    targetScore = state.targetScore,
                    onSelect = { viewModel.setTargetScore(it) }
                )
            }

            Spacer(Modifier.height(14.dp))

            NeonActionButton(
                text = "START MATCH — SPIN THE WHEEL!",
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
            "WIN CONDITION",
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
                    color = if (selected) NurrelsColors.Gold.copy(alpha = 0.2f) else NurrelsColors.Surface,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) NurrelsColors.Gold else NurrelsColors.CardBorder
                    )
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

@Composable
fun FreeForAllSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    var typedPhrase by remember { mutableStateOf("") }
    var optionalVoiceAnswer by remember { mutableStateOf("") }

    NeonBackground(accentColor = NurrelsColors.Magenta, secondaryAccent = NurrelsColors.Purple) {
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
                        .background(NurrelsColors.SurfaceElevated)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "FREE-FOR-ALL MODE",
                        color = NurrelsColors.Magenta,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        "Say Anything You Want",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "HOW DO YOU WANT TO PLAY THIS ROUND?",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StyleChip(
                        title = "Mimic & Flip",
                        desc = "Say it backwards, flip forwards for team",
                        selected = state.ffaStyle == FreeForAllStyle.MIMIC_AND_FLIP,
                        accent = NurrelsColors.Cyan,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setFreeForAllStyle(FreeForAllStyle.MIMIC_AND_FLIP) }
                    )
                    StyleChip(
                        title = "Instant Reverse",
                        desc = "Play your phrase straight in reverse to guess",
                        selected = state.ffaStyle == FreeForAllStyle.DIRECT_REVERSE,
                        accent = NurrelsColors.Magenta,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setFreeForAllStyle(FreeForAllStyle.DIRECT_REVERSE) }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NurrelsColors.Surface)
                        .border(1.dp, NurrelsColors.CardBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp)
                ) {
                    InputTab(
                        label = "Speak Anything",
                        icon = Icons.Rounded.Mic,
                        selected = state.ffaUseVoiceInput,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setFreeForAllInputMode(true) }
                    )
                    InputTab(
                        label = "Type (AI Voice)",
                        icon = Icons.Rounded.Keyboard,
                        selected = !state.ffaUseVoiceInput,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setFreeForAllInputMode(false) }
                    )
                }

                if (state.ffaUseVoiceInput) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = NurrelsColors.Surface,
                        border = BorderStroke(1.5.dp, NurrelsColors.Magenta.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (state.isRecording) "RECORDING YOUR PHRASE..." else "TAP MIC & SAY ANY PHRASE",
                                color = if (state.isRecording) NurrelsColors.Coral else NurrelsColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )

                            Spacer(Modifier.height(14.dp))

                            LiveMicWaveform(
                                bars = state.liveWaveBars,
                                color = if (state.isRecording) NurrelsColors.Coral else NurrelsColors.Magenta
                            )

                            Spacer(Modifier.height(14.dp))

                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state.isRecording) NurrelsColors.Coral else NurrelsColors.Magenta
                                    )
                                    .clickable {
                                        if (state.isRecording) {
                                            viewModel.stopFfaVoiceRecording(optionalVoiceAnswer)
                                        } else {
                                            onEnsureMicPermission { viewModel.startFfaVoiceRecording() }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (state.isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = "Record Phrase",
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = if (state.isRecording) {
                                    "Tap stop when done (${String.format("%.1fs", state.recordingElapsedMs / 1000f)})"
                                } else {
                                    "Secretly speak your phrase — we'll reverse it instantly!"
                                },
                                color = NurrelsColors.TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(16.dp))

                            OutlinedTextField(
                                value = optionalVoiceAnswer,
                                onValueChange = { optionalVoiceAnswer = it },
                                label = { Text("Optional: write answer for auto-checking") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NurrelsColors.Cyan,
                                    unfocusedBorderColor = NurrelsColors.CardBorder,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = NurrelsColors.Cyan,
                                    unfocusedLabelColor = NurrelsColors.TextMuted
                                )
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = NurrelsColors.Surface,
                        border = BorderStroke(1.5.dp, NurrelsColors.Cyan.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "TYPE A SECRET PHRASE",
                                color = NurrelsColors.Cyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            OutlinedTextField(
                                value = typedPhrase,
                                onValueChange = { typedPhrase = it },
                                placeholder = { Text("e.g. Aston Villa, Put the kettle on...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NurrelsColors.Cyan,
                                    unfocusedBorderColor = NurrelsColors.CardBorder,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            NeonActionButton(
                                text = if (state.isSynthesizing) "GENERATING AI VOICE..." else "GENERATE & PLAY!",
                                enabled = typedPhrase.isNotBlank() && !state.isSynthesizing,
                                onClick = { viewModel.startFfaTypedPhrase(typedPhrase) },
                                gradient = listOf(NurrelsColors.Magenta, NurrelsColors.Purple),
                                textColor = Color.White
                            )
                        }
                    }
                }

                state.recordError?.let { err ->
                    Text(err, color = NurrelsColors.Coral, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                state.synthError?.let { err ->
                    Text(err, color = NurrelsColors.Coral, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else NurrelsColors.Surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else NurrelsColors.CardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                title,
                color = if (selected) Color.White else NurrelsColors.TextSecondary,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                desc,
                color = NurrelsColors.TextMuted,
                fontSize = 11.sp,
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
            .padding(vertical = 10.dp),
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
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
