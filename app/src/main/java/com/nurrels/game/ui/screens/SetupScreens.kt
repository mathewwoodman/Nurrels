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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RecordVoiceOver
import com.nurrels.game.ui.components.springPressScale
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
import androidx.compose.ui.text.font.FontStyle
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
import com.nurrels.game.ui.components.SlurDisplayFontFamily
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.BattleRule
import com.nurrels.game.viewmodel.GameUiState
import com.nurrels.game.viewmodel.GameViewModel
import com.nurrels.game.viewmodel.PhraseSource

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
    demoStep: Int = 0,
    onPlayDemo: () -> Unit = {},
    onStopDemo: () -> Unit = {},
    onPlayCoop: () -> Unit,
    onPlayBattle: () -> Unit,
    onPlayKaraoke: () -> Unit,
    onPlayTapeRot: () -> Unit,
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(22.dp))

                // TOP HERO: Giant Cassette Mascot + Neon SLUR PNG
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mascot_plain),
                        contentDescription = "SLUR Mascot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .aspectRatio(418f / 282f)
                            .scale(bobScale)
                    )
                    Spacer(Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.slur_wordmark),
                        contentDescription = "SLUR",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .aspectRatio(880f / 304f)
                    )
                }

                // VISUAL MODE ART BANNERS: Co-op / Battle / Karaoke + Side-by-side Tape Rot | Free Play
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VisualModeBanner(
                        title = "CO-OP",
                        subtitle = "Team up. Beat the tape.",
                        artworkRes = R.drawable.mode_1v1,
                        accentColor = NurrelsColors.Gold,
                        bannerHeight = 92.dp,
                        onClick = onPlayCoop
                    )

                    VisualModeBanner(
                        title = "BATTLE",
                        subtitle = "Solo, 1v1, Teams, or 60s Blitz.",
                        artworkRes = R.drawable.mode_teams,
                        accentColor = NurrelsColors.Cyan,
                        bannerHeight = 92.dp,
                        onClick = onPlayBattle
                    )

                    VisualModeBanner(
                        title = "KARAOKE",
                        subtitle = "Sing it. Flip it. Harmonize the chaos.",
                        artworkRes = R.drawable.mode_karaoke,
                        accentColor = NurrelsColors.Magenta,
                        bannerHeight = 92.dp,
                        onClick = onPlayKaraoke
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactVisualModeTile(
                            title = "TAPE ROT",
                            subtitle = "Audio telephone",
                            artworkRes = R.drawable.mode_taperot,
                            accentColor = NurrelsColors.Gold,
                            modifier = Modifier.weight(1f),
                            onClick = onPlayTapeRot
                        )
                        CompactVisualModeTile(
                            title = "FREE PLAY",
                            subtitle = "No timer. No points.",
                            artworkRes = R.drawable.mode_freeplay,
                            accentColor = NurrelsColors.Purple,
                            modifier = Modifier.weight(1f),
                            onClick = onPlayFreePlay
                        )
                    }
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
            onDismissRequest = {
                onStopDemo()
                showRules = false
            },
            containerColor = NurrelsColors.Surface,
            titleContentColor = Color.White,
            textContentColor = NurrelsColors.TextSecondary,
            title = {
                Text(
                    "HOW TO PLAY",
                    fontFamily = SlurDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    modifier = Modifier.padding(end = 10.dp)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (demoStep > 0) listOf(NurrelsColors.Magenta.copy(alpha = 0.35f), NurrelsColors.Cyan.copy(alpha = 0.35f))
                                    else listOf(NurrelsColors.Cyan.copy(alpha = 0.22f), NurrelsColors.Magenta.copy(alpha = 0.22f))
                                )
                            )
                            .border(1.5.dp, if (demoStep > 0) NurrelsColors.Gold else NurrelsColors.Cyan, RoundedCornerShape(14.dp))
                            .clickable { onPlayDemo() }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = if (demoStep > 0) NurrelsColors.Gold else NurrelsColors.Cyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when (demoStep) {
                                        1 -> "1/2 • REAL PHRASE: \"ASTON VILLA\""
                                        2 -> "2/2 • MIMIC THIS BACKWARDS!"
                                        else -> "HEAR A 5-SEC EXAMPLE (\"ASTON VILLA\")"
                                    },
                                    color = if (demoStep > 0) NurrelsColors.Gold else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (demoStep == 0) {
                                    "Tap to hear forwards -> backwards -> guess"
                                } else {
                                    "Tap to stop • Copy what you hear & we flip it forwards!"
                                },
                                color = NurrelsColors.TextSecondary,
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    RuleStep("1", "Co-op", "Play up to 20 rounds as a group. Copy the reverse audio and crack it together.")
                    RuleStep("2", "Battle (Solo, 1v1, Teams & 60s Blitz)", "Mixtape (our word deck) or Freestyle (your own voice) in Traditional, Pass the Bomb, or 60s Blitz.")
                    RuleStep("3", "Backwards Karaoke", "Sing a lyric forwards (max 20s), pass the reversed vocal around, then mix the choir!")
                    RuleStep("4", "Tape Rot & Free Play", "Mutate a phrase down a backwards telephone chain in Tape Rot, or test any phrase in Free Play.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onStopDemo()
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
fun VisualModeBanner(
    title: String,
    subtitle: String,
    artworkRes: Int,
    accentColor: Color,
    bannerHeight: androidx.compose.ui.unit.Dp = 108.dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .springPressScale(interactionSource)
            .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = accentColor, spotColor = accentColor)
            .clip(RoundedCornerShape(24.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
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
                        0.0f to Color(0xF20E0A22),
                        0.56f to Color(0xCC100B26),
                        0.84f to Color(0x28100B26),
                        1.0f to Color.Transparent
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.74f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title.uppercase(),
                color = Color.White,
                fontSize = 27.sp,
                fontFamily = SlurDisplayFontFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = accentColor,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun CompactVisualModeTile(
    title: String,
    subtitle: String,
    artworkRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(94.dp)
            .springPressScale(interactionSource)
            .shadow(12.dp, RoundedCornerShape(22.dp), ambientColor = accentColor, spotColor = accentColor)
            .clip(RoundedCornerShape(22.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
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
                    Brush.verticalGradient(
                        0.0f to Color(0x550E0A22),
                        0.45f to Color(0xB80E0A22),
                        1.0f to Color(0xF20E0A22)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = title.uppercase(),
                color = Color.White,
                fontSize = 21.sp,
                fontFamily = SlurDisplayFontFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = subtitle,
                color = accentColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun SetupSubMenuHeader(
    title: String,
    kicker: String?,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(NurrelsColors.SurfaceElevated.copy(alpha = 0.75f))
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title.uppercase(),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontFamily = SlurDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier.padding(end = 10.dp)
                )
                if (!kicker.isNullOrBlank()) {
                    Text(
                        kicker,
                        color = NurrelsColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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
// BATTLE HUB (SOLO / 1V1 / TEAMS / 60s BLITZ — MATCHING HOMEPAGE ART BANNERS)
// -----------------------------------------------------------------------------
@Composable
fun BattleHubScreen(
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = NurrelsColors.Cyan, secondaryAccent = NurrelsColors.Magenta) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = "Battle",
                kicker = "Pick your arena",
                onBack = { viewModel.goHome() }
            )

            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                VisualModeBanner(
                    title = "SOLO",
                    subtitle = "Listen backwards, mimic it, and beat your best score.",
                    artworkRes = R.drawable.mode_solo,
                    accentColor = NurrelsColors.Gold,
                    bannerHeight = 112.dp,
                    onClick = { viewModel.openSoloSetup() }
                )

                VisualModeBanner(
                    title = "1V1",
                    subtitle = "Head-to-head on one phone — take turns cracking phrases.",
                    artworkRes = R.drawable.mode_1v1,
                    accentColor = NurrelsColors.Cyan,
                    bannerHeight = 112.dp,
                    onClick = { viewModel.selectBattlePlayers(oneOnOne = true) }
                )

                VisualModeBanner(
                    title = "TEAMS",
                    subtitle = "2–4 teams race round-by-round to a target score.",
                    artworkRes = R.drawable.mode_teams,
                    accentColor = NurrelsColors.Magenta,
                    bannerHeight = 112.dp,
                    onClick = { viewModel.selectBattlePlayers(oneOnOne = false) }
                )

                VisualModeBanner(
                    title = "60s BLITZ",
                    subtitle = "Rapid-fire 1–2 word sprint against one clock.",
                    artworkRes = R.drawable.mode_blitz,
                    accentColor = Color(0xFFFF6B35),
                    bannerHeight = 112.dp,
                    onClick = { viewModel.openBlitzSetup() }
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// BATTLE SUB-MENU 1: PHRASE SOURCE (MIXTAPE vs FREESTYLE)
// -----------------------------------------------------------------------------
@Composable
fun BattleSourceScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val label = if (state.battleIsOneOnOne) "1v1" else "Teams"

    NeonBackground(accentColor = NurrelsColors.Cyan, secondaryAccent = NurrelsColors.Purple) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = label,
                kicker = "Where do the phrases come from?",
                onBack = { viewModel.handleSystemBack() }
            )

            Spacer(Modifier.height(28.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                VisualModeBanner(
                    title = "MIXTAPE",
                    subtitle = "Spin our categories & roll 1–4 words.",
                    artworkRes = R.drawable.mode_mixtape,
                    accentColor = NurrelsColors.Cyan,
                    bannerHeight = 152.dp,
                    onClick = { viewModel.selectBattlePhraseSource(PhraseSource.MIXTAPE) }
                )

                VisualModeBanner(
                    title = "FREESTYLE",
                    subtitle = if (state.battleIsOneOnOne) {
                        "Record any phrase you want and arm a Pass the Bomb trap."
                    } else {
                        "Record any phrase you want. Make them suffer."
                    },
                    artworkRes = R.drawable.mode_freestyle,
                    accentColor = NurrelsColors.Magenta,
                    bannerHeight = 152.dp,
                    onClick = { viewModel.selectBattlePhraseSource(PhraseSource.FREESTYLE) }
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// BATTLE SUB-MENU 2: SCORING RULES (TRADITIONAL vs PASS THE BOMB)
// -----------------------------------------------------------------------------
@Composable
fun BattleScoringScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val formatLabel = if (state.battleIsOneOnOne) "1v1" else "Teams"
    val sourceLabel = if (state.phraseSource == PhraseSource.MIXTAPE) "Mixtape" else "Freestyle"

    val tradDesc = if (state.battleIsOneOnOne) {
        "Score points by answering your own clip correctly."
    } else {
        "Score points by your team answering correctly."
    }

    NeonBackground(accentColor = NurrelsColors.Gold, secondaryAccent = NurrelsColors.Magenta) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = "$formatLabel • $sourceLabel",
                kicker = "Pick how you score",
                onBack = { viewModel.handleSystemBack() }
            )

            Spacer(Modifier.height(28.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                VisualModeBanner(
                    title = "TRADITIONAL",
                    subtitle = tradDesc,
                    artworkRes = R.drawable.mode_traditional,
                    accentColor = NurrelsColors.Cyan,
                    bannerHeight = 156.dp,
                    onClick = { viewModel.selectBattleScoring(BattleRule.TRADITIONAL) }
                )

                VisualModeBanner(
                    title = "PASS THE BOMB",
                    subtitle = "Score points on the other teams answering incorrectly.",
                    artworkRes = R.drawable.mode_bomb,
                    accentColor = NurrelsColors.Gold,
                    bannerHeight = 156.dp,
                    onClick = { viewModel.selectBattleScoring(BattleRule.PASS_THE_BOMB) }
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SOLO & CO-OP ROUND STEPPER SETUP (1–20 ROUNDS OR ENDLESS, ANSWER ALWAYS HIDDEN)
// -----------------------------------------------------------------------------
@Composable
fun SoloSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    RoundRunSetupBody(
        title = "Solo",
        tagline = "Just you, your dignity, and a personal best.",
        selectedRounds = state.soloTotalRounds,
        bestScore = state.soloBestScore,
        bestStreak = state.soloBestStreak,
        accent = NurrelsColors.Gold,
        secondary = NurrelsColors.Cyan,
        onBack = { viewModel.handleSystemBack() },
        onSelectRounds = { viewModel.setSoloTotalRounds(it) },
        onPlay = { viewModel.startSoloMatch() }
    )
}

@Composable
fun CoopSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    RoundRunSetupBody(
        title = "Co-op",
        tagline = "One squad, hidden phrases. Chase a high score together.",
        selectedRounds = state.coopTotalRounds,
        bestScore = state.coopBestScore,
        bestStreak = state.coopBestStreak,
        accent = NurrelsColors.Gold,
        secondary = NurrelsColors.Cyan,
        onBack = { viewModel.goHome() },
        onSelectRounds = { viewModel.setCoopTotalRounds(it) },
        onPlay = { viewModel.startCoopMatch() }
    )
}

@Composable
private fun RoundRunSetupBody(
    title: String,
    tagline: String,
    selectedRounds: Int?,
    bestScore: Int,
    bestStreak: Int,
    accent: Color,
    secondary: Color,
    onBack: () -> Unit,
    onSelectRounds: (Int?) -> Unit,
    onPlay: () -> Unit
) {
    NeonBackground(accentColor = accent, secondaryAccent = secondary) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = title,
                kicker = tagline,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mascot_plain),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.46f)
                        .aspectRatio(418f / 282f)
                )

                if (bestScore > 0 || bestStreak > 0) {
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$bestScore PTS  •  ",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Best streak",
                                tint = NurrelsColors.Gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = "$bestStreak",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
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
                                onSelectRounds(next)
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
                                onSelectRounds(next)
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
                                    .clickable { onSelectRounds(value) }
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
                onClick = onPlay,
                gradient = listOf(NurrelsColors.Gold, Color(0xFFF77F00)),
                textColor = Color(0xFF1A0E00)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// BATTLE ROSTER & TARGET SETUP (CLEAN FINAL STEP — ZERO CLUTTER!)
// -----------------------------------------------------------------------------
@Composable
fun BattleSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val formatTag = if (state.battleIsOneOnOne) "1V1" else "TEAMS"
    val sourceTag = if (state.phraseSource == PhraseSource.MIXTAPE) "MIXTAPE" else "FREESTYLE"
    val ruleTag = if (state.battleRule == BattleRule.PASS_THE_BOMB) "PASS THE BOMB" else "TRADITIONAL"

    NeonBackground(accentColor = NurrelsColors.Cyan, secondaryAccent = NurrelsColors.Magenta) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = "Lineup",
                kicker = "$formatTag • $sourceTag • $ruleTag",
                onBack = { viewModel.handleSystemBack() }
            )

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.battleIsOneOnOne) {
                    Text(
                        "PLAYERS",
                        color = NurrelsColors.TextSecondary,
                        fontSize = 12.sp,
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

                Spacer(Modifier.height(6.dp))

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
// FREE PLAY & FREESTYLE COMPOSE (NO SECRET ANSWER BOX ANYWHERE!)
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
        allowTypeTab = true,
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
    val badge = if (state.isPassTheBomb) {
        "${state.currentTeam.name.uppercase()} — RECORD YOUR BOMB PHRASE"
    } else {
        "${state.currentTeam.name.uppercase()} — RECORD ANY PHRASE"
    }
    CustomPhraseComposeBody(
        title = if (state.isPassTheBomb) "Set the Bomb" else "Freestyle",
        subtitleBadge = badge,
        showScoreboard = true,
        allowTypeTab = false,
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
    allowTypeTab: Boolean,
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    var typedPhrase by remember { mutableStateOf("") }
    val useVoice = if (allowTypeTab) state.ffaUseVoiceInput else true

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
                    coopTotalRounds = state.activeTotalRounds,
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
                        text = title.uppercase(),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
            ) {
                if (subtitleBadge != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.isPassTheBomb) Icons.Rounded.Bolt else Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = NurrelsColors.Gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = subtitleBadge,
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Spacer(Modifier.height(6.dp))
                }

                if (allowTypeTab) {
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
                }

                if (useVoice) {
                    val cueText = when {
                        state.isPassTheBomb -> "Say any phrase FORWARDS — don't try to speak backwards!"
                        !allowTypeTab -> "Say any phrase FORWARDS — your team guesses it flipped!"
                        else -> "Speak clearly FORWARDS — we flip it backwards to guess!"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.isPassTheBomb) Icons.Rounded.Bolt else Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = NurrelsColors.Cyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = cueText,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                    ) {
                        LiveMicWaveform(
                            bars = state.liveWaveBars,
                            color = if (state.isRecording) NurrelsColors.Coral else NurrelsColors.Magenta.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        )

                        HoldToRecordButton(
                            isRecording = state.isRecording,
                            isProcessing = state.isProcessingRecording,
                            buttonSize = 118.dp,
                            reelSize = 248.dp,
                            glowColor = NurrelsColors.Magenta,
                            liveWaveBars = state.liveWaveBars,
                            onEnsureMicPermission = onEnsureMicPermission,
                            onStartRecording = { viewModel.startFfaVoiceRecording() },
                            onCompleteRecording = { viewModel.stopFfaVoiceRecording() },
                            onCancelRecording = { viewModel.cancelActiveRecording() }
                        )

                        Text(
                            text = when {
                                state.isProcessingRecording -> "REVERSING..."
                                state.isRecording -> "REC ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — RELEASE"
                                else -> "HOLD TO RECORD"
                            },
                            color = if (state.isRecording) NurrelsColors.Coral else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp
                        )

                        state.recordError?.let { err ->
                            Spacer(Modifier.height(4.dp))
                            Text(err, color = NurrelsColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = null,
                                tint = NurrelsColors.Cyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Type any phrase — we'll reverse the voice for a player to mimic.",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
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
