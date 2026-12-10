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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.R
import com.nurrels.game.ui.components.HoldToRecordButton
import com.nurrels.game.ui.components.LiveMicWaveform
import com.nurrels.game.ui.components.NeonActionButton
import com.nurrels.game.ui.components.NeonBackground
import com.nurrels.game.ui.components.RecordingPulseAura
import com.nurrels.game.ui.components.ScoreboardBar
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.BattleRule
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
    onPlayCoop: () -> Unit,
    onPlayBattle: () -> Unit,
    onPlayFreePlay: () -> Unit,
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
                // TOP HALF HERO: Giant Cassette Mascot + Neon SLUR PNG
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

                // BOTTOM HALF: 3 Full-Bleed Mode Art Banners (Co-op / Battle / Free Play)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VisualModeBanner(
                        title = "Co-op",
                        subtitle = "Everyone cracks it together",
                        artworkRes = R.drawable.mode_1v1,
                        accentColor = NurrelsColors.Gold,
                        onClick = onPlayCoop
                    )

                    VisualModeBanner(
                        title = "Battle",
                        subtitle = "1v1 or Teams • Traditional & Bomb",
                        artworkRes = R.drawable.mode_teams,
                        accentColor = NurrelsColors.Cyan,
                        onClick = onPlayBattle
                    )

                    VisualModeBanner(
                        title = "Free Play",
                        subtitle = "Say or type anything",
                        artworkRes = R.drawable.mode_freeplay,
                        accentColor = NurrelsColors.Magenta,
                        onClick = onPlayFreePlay
                    )
                }
            }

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
                    RuleStep("1", "Co-op", "Play up to 20 rounds as a group. Answer stays hidden — listen in reverse, mimic it, and crack the clip together.")
                    RuleStep("2", "Battle (1v1 & Teams)", "Go head-to-head in Traditional mode or Pass the Bomb — record your own phrase and score if opponents can't defuse it.")
                    RuleStep("3", "Free Play", "No score or rounds — say or type anything and hear it flipped.")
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

// -----------------------------------------------------------------------------
// STANDALONE CO-OP SETUP (1–20 ROUNDS OR ENDLESS, ANSWER ALWAYS HIDDEN)
// -----------------------------------------------------------------------------
@Composable
fun CoopSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val selectedRounds = state.coopTotalRounds

    NeonBackground(accentColor = NurrelsColors.Gold, secondaryAccent = NurrelsColors.Cyan) {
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
                    "Co-op",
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (state.coopBestScore > 0 || state.coopBestStreak > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(NurrelsColors.Gold.copy(alpha = 0.14f))
                            .border(1.5.dp, NurrelsColors.Gold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, null, tint = NurrelsColors.Gold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("HIGH SCORE", color = NurrelsColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        }
                        Text(
                            text = "${state.coopBestScore} PTS • 🔥 ${state.coopBestStreak}",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Giant Round Counter Stepper (1..20 or ∞)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(NurrelsColors.Surface.copy(alpha = 0.85f))
                        .padding(vertical = 22.dp, horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ROUNDS",
                        color = NurrelsColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val next = when {
                                    selectedRounds == null -> 20
                                    selectedRounds <= 1 -> 1
                                    else -> selectedRounds - 1
                                }
                                viewModel.setCoopTotalRounds(next)
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                        ) {
                            Icon(Icons.Rounded.Remove, "Fewer rounds", tint = Color.White, modifier = Modifier.size(26.dp))
                        }

                        Text(
                            text = selectedRounds?.toString() ?: "∞",
                            color = NurrelsColors.Gold,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Black
                        )

                        IconButton(
                            onClick = {
                                val next = when {
                                    selectedRounds == null -> 20
                                    selectedRounds >= 20 -> 20
                                    else -> selectedRounds + 1
                                }
                                viewModel.setCoopTotalRounds(next)
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                        ) {
                            Icon(Icons.Rounded.Add, "More rounds", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5 to "5", 10 to "10", 15 to "15", 20 to "20", null to "∞").forEach { (value, label) ->
                            val isSel = selectedRounds == value
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSel) NurrelsColors.Gold.copy(alpha = 0.24f)
                                        else Color.White.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        width = if (isSel) 1.8.dp else 1.dp,
                                        color = if (isSel) NurrelsColors.Gold else Color.Transparent,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { viewModel.setCoopTotalRounds(value) }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) NurrelsColors.Gold else Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            NeonActionButton(
                text = "PLAY",
                onClick = { viewModel.startCoopMatch() },
                gradient = listOf(NurrelsColors.Gold, Color(0xFFF77F00)),
                textColor = Color(0xFF1A0E00)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// BATTLE SETUP (1v1 OR TEAMS • TRADITIONAL OR PASS THE BOMB • HIDE ANSWER)
// -----------------------------------------------------------------------------
@Composable
fun BattleSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = NurrelsColors.Cyan, secondaryAccent = NurrelsColors.Magenta) {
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
                    "Battle",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // FORMAT: 1v1 vs TEAMS
                Text(
                    "PLAYERS",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StyleChip(
                        title = "⚔️ 1v1",
                        desc = "Two players, one phone",
                        selected = state.battleIsOneOnOne,
                        accent = NurrelsColors.Gold,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setBattleFormat(true) }
                    )
                    StyleChip(
                        title = "🏆 Teams",
                        desc = "2–4 teams head-to-head",
                        selected = !state.battleIsOneOnOne,
                        accent = NurrelsColors.Cyan,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setBattleFormat(false) }
                    )
                }

                // RULE STYLE: TRADITIONAL vs PASS THE BOMB
                Text(
                    "MODE",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StyleChip(
                        title = "🎙️ Traditional",
                        desc = if (state.battleIsOneOnOne) "Mimic & guess own clip" else "Your team guesses",
                        selected = state.battleRule == BattleRule.TRADITIONAL,
                        accent = NurrelsColors.Cyan,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setBattleRule(BattleRule.TRADITIONAL) }
                    )
                    StyleChip(
                        title = "💣 Pass the Bomb",
                        desc = "Score if others fail",
                        selected = state.battleRule == BattleRule.PASS_THE_BOMB,
                        accent = NurrelsColors.Magenta,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setBattleRule(BattleRule.PASS_THE_BOMB) }
                    )
                }

                // HIDE ANSWER TOGGLE (Teams Traditional only; 1v1 Traditional is always hidden)
                if (!state.battleIsOneOnOne && state.battleRule == BattleRule.TRADITIONAL) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (state.hideAnswerInTeams) NurrelsColors.Purple.copy(alpha = 0.24f)
                                else NurrelsColors.Surface.copy(alpha = 0.72f)
                            )
                            .border(
                                width = if (state.hideAnswerInTeams) 1.5.dp else 1.dp,
                                color = if (state.hideAnswerInTeams) NurrelsColors.Magenta else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.setHideAnswerInTeams(!state.hideAnswerInTeams) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = if (state.hideAnswerInTeams) NurrelsColors.Magenta else NurrelsColors.TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Hide Answer",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                "Speaker mimics audio by ear too",
                                color = NurrelsColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    if (state.hideAnswerInTeams) NurrelsColors.Magenta
                                    else Color.White.copy(alpha = 0.12f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.hideAnswerInTeams) {
                                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // PLAYER / TEAM NAMES
                if (state.battleIsOneOnOne) {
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
                } else {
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
                }

                WinConditionSelector(
                    targetScore = state.targetScore,
                    onSelect = { viewModel.setTargetScore(it) }
                )
            }

            Spacer(Modifier.height(14.dp))

            NeonActionButton(
                text = "PLAY",
                onClick = { viewModel.startBattleMatch() },
                gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8))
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
                        Spacer(Modifier.height(4.dp))
                        Text(
                            label,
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
// FREE PLAY & PASS THE BOMB COMPOSE SCREENS (SPEAK / TYPE + HOLD-TO-RECORD)
// -----------------------------------------------------------------------------
@Composable
fun FreePlaySetupScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    CustomPhraseComposeBody(
        title = "Free Play",
        subtitleBadge = null,
        showScoreboard = false,
        state = state,
        viewModel = viewModel,
        onEnsureMicPermission = onEnsureMicPermission
    )
}

@Composable
fun PassBombComposeScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    CustomPhraseComposeBody(
        title = "Set the Bomb",
        subtitleBadge = "💣 ${state.currentTeam.name.uppercase()} — RECORD OR TYPE YOUR PHRASE",
        showScoreboard = true,
        state = state,
        viewModel = viewModel,
        onEnsureMicPermission = onEnsureMicPermission
    )
}

@Composable
private fun CustomPhraseComposeBody(
    title: String,
    subtitleBadge: String?,
    showScoreboard: Boolean,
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
        RecordingPulseAura(isActive = state.isRecording)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 14.dp)
        ) {
            if (showScoreboard) {
                ScoreboardBar(
                    mode = state.mode,
                    teams = state.teams,
                    currentTeamIndex = state.currentTeamIndex,
                    targetScore = state.targetScore,
                    coopScore = state.coopScore,
                    streakCount = state.streakCount,
                    roundNumber = state.roundNumber,
                    coopTotalRounds = state.coopTotalRounds,
                    onHomeClick = { viewModel.goHome() }
                )
            } else {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                        title,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
            ) {
                if (subtitleBadge != null) {
                    Text(
                        text = subtitleBadge,
                        color = NurrelsColors.Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                } else {
                    Spacer(Modifier.height(6.dp))
                }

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

                Spacer(Modifier.height(18.dp))

                if (state.ffaUseVoiceInput) {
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
                                    .height(54.dp)
                            )

                            HoldToRecordButton(
                                isRecording = state.isRecording,
                                isProcessing = state.isProcessingRecording,
                                buttonSize = 132.dp,
                                reelSize = 276.dp,
                                glowColor = NurrelsColors.Magenta,
                                onEnsureMicPermission = onEnsureMicPermission,
                                onStartRecording = { viewModel.startFfaVoiceRecording() },
                                onCompleteRecording = { viewModel.stopFfaVoiceRecording(optionalVoiceAnswer) },
                                onCancelRecording = { viewModel.cancelActiveRecording() }
                            )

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

                        Spacer(Modifier.height(14.dp))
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
