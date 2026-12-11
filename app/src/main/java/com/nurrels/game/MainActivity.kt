package com.nurrels.game

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nurrels.game.ui.screens.BattleHubScreen
import com.nurrels.game.ui.screens.BattleScoringScreen
import com.nurrels.game.ui.screens.BattleSetupScreen
import com.nurrels.game.ui.screens.BattleSourceScreen
import com.nurrels.game.ui.screens.BlitzPlayScreen
import com.nurrels.game.ui.screens.BlitzSetupScreen
import com.nurrels.game.ui.screens.BlitzSummaryScreen
import com.nurrels.game.ui.screens.ComedyReplayScreen
import com.nurrels.game.ui.screens.CoopSetupScreen
import com.nurrels.game.ui.screens.DiceRollScreen
import com.nurrels.game.ui.screens.FreePlaySetupScreen
import com.nurrels.game.ui.screens.HomeScreen
import com.nurrels.game.ui.screens.KaraokeGenreScreen
import com.nurrels.game.ui.screens.KaraokeLeadScreen
import com.nurrels.game.ui.screens.KaraokeMixerScreen
import com.nurrels.game.ui.screens.KaraokePassScreen
import com.nurrels.game.ui.screens.KaraokeSingerScreen
import com.nurrels.game.ui.screens.KaraokeSourceScreen
import com.nurrels.game.ui.screens.PassBombComposeScreen
import com.nurrels.game.ui.screens.PassDeviceScreen
import com.nurrels.game.ui.screens.PromptAndRecordScreen
import com.nurrels.game.ui.screens.ResultSplashScreen
import com.nurrels.game.ui.screens.SoloSetupScreen
import com.nurrels.game.ui.screens.SplashScreen
import com.nurrels.game.ui.screens.TapeRotMimicScreen
import com.nurrels.game.ui.screens.TapeRotOriginScreen
import com.nurrels.game.ui.screens.TapeRotPassScreen
import com.nurrels.game.ui.screens.TapeRotRevealScreen
import com.nurrels.game.ui.screens.TapeRotSourceScreen
import com.nurrels.game.ui.screens.TeamGuessScreen
import com.nurrels.game.ui.screens.TopicWheelScreen
import com.nurrels.game.ui.screens.VictoryScreen
import com.nurrels.game.ui.screens.WalkthroughScreen
import com.nurrels.game.ui.theme.NurrelsTheme
import com.nurrels.game.viewmodel.GameScreen
import com.nurrels.game.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            NurrelsTheme {
                SlurApp()
            }
        }
    }
}

private fun screenRank(screen: GameScreen): Int = when (screen) {
    GameScreen.SPLASH -> 0
    GameScreen.WALKTHROUGH -> 0
    GameScreen.HOME -> 1
    GameScreen.COOP_SETUP,
    GameScreen.BATTLE_HUB,
    GameScreen.FREE_PLAY_SETUP,
    GameScreen.KARAOKE_SOURCE,
    GameScreen.TAPE_ROT_SOURCE -> 2
    GameScreen.SOLO_SETUP,
    GameScreen.BATTLE_SOURCE,
    GameScreen.BLITZ_SETUP,
    GameScreen.KARAOKE_GENRE,
    GameScreen.TAPE_ROT_ORIGIN -> 3
    GameScreen.BATTLE_SCORING,
    GameScreen.KARAOKE_LEAD,
    GameScreen.TAPE_ROT_PASS -> 4
    GameScreen.BATTLE_SETUP,
    GameScreen.KARAOKE_PASS,
    GameScreen.TAPE_ROT_MIMIC -> 5
    GameScreen.PASS_BOMB_COMPOSE,
    GameScreen.TOPIC_WHEEL,
    GameScreen.KARAOKE_SINGER -> 6
    GameScreen.DICE_ROLL,
    GameScreen.KARAOKE_MIXER,
    GameScreen.TAPE_ROT_REVEAL,
    GameScreen.BLITZ_PLAY -> 7
    GameScreen.PROMPT_AND_RECORD,
    GameScreen.BLITZ_SUMMARY -> 8
    GameScreen.TEAM_GUESS -> 9
    GameScreen.RESULT_SPLASH -> 10
    GameScreen.COMEDY_REPLAY -> 11
    GameScreen.PASS_DEVICE -> 12
    GameScreen.VICTORY -> 13
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SlurApp(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var pendingMicAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingMicAction?.invoke()
        } else {
            Toast.makeText(
                context,
                "Microphone permission is needed to record your backwards attempt!",
                Toast.LENGTH_SHORT
            ).show()
        }
        pendingMicAction = null
    }

    fun ensureMicPermission(action: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            action()
        } else {
            pendingMicAction = action
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    BackHandler(enabled = state.screen != GameScreen.HOME && state.screen != GameScreen.SPLASH) {
        if (state.screen == GameScreen.WALKTHROUGH) {
            viewModel.completeWalkthrough()
        } else {
            viewModel.handleSystemBack()
        }
    }

    SharedTransitionLayout {
        AnimatedContent(
            targetState = state.screen,
            transitionSpec = {
                val isResultToReplay =
                    initialState == GameScreen.RESULT_SPLASH && targetState == GameScreen.COMEDY_REPLAY
                val isSplashTransition =
                    initialState == GameScreen.SPLASH && (targetState == GameScreen.HOME || targetState == GameScreen.WALKTHROUGH)

                when {
                    isResultToReplay -> {
                        // Clean handoff so the shared mascot glides smoothly into the replay header without ghosting
                        fadeIn(tween(240, delayMillis = 50)) togetherWith fadeOut(tween(130))
                    }
                    isSplashTransition -> {
                        fadeIn(tween(260)) togetherWith fadeOut(tween(140))
                    }
                    else -> {
                        val goingBack = targetState == GameScreen.HOME ||
                            screenRank(targetState) < screenRank(initialState)
                        val slideSpec = spring<androidx.compose.ui.unit.IntOffset>(
                            dampingRatio = 0.88f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                        if (goingBack) {
                            (slideInHorizontally(slideSpec) { -it } + fadeIn(tween(160))) togetherWith
                                (slideOutHorizontally(tween(180)) { it / 2 } + fadeOut(tween(110)))
                        } else {
                            (slideInHorizontally(slideSpec) { it } + fadeIn(tween(160))) togetherWith
                                (slideOutHorizontally(tween(180)) { -it / 2 } + fadeOut(tween(110)))
                        }
                    }
                }
            },
            label = "screenTransition"
        ) { screen ->
            when (screen) {
                GameScreen.SPLASH -> SplashScreen()

                GameScreen.WALKTHROUGH -> WalkthroughScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )

                GameScreen.HOME -> HomeScreen(
                    demoStep = state.demoStep,
                    onPlayDemo = { viewModel.playDemoExample() },
                    onStopDemo = { viewModel.stopDemoExample() },
                    onOpenWalkthrough = { viewModel.openWalkthrough() },
                    onPlayCoop = {
                        viewModel.soundEffects.playTapeClick()
                        viewModel.openCoopSetup()
                    },
                    onPlayBattle = {
                        viewModel.soundEffects.playTapeClick()
                        viewModel.openBattleHub()
                    },
                    onPlayKaraoke = {
                        viewModel.soundEffects.playTapeClick()
                        viewModel.openKaraokeSource()
                    },
                    onPlayTapeRot = {
                        viewModel.soundEffects.playTapeClick()
                        viewModel.openTapeRotSource()
                    },
                    onPlayFreePlay = {
                        viewModel.soundEffects.playTapeClick()
                        viewModel.openFreePlaySetup()
                    },
                    onHapticTap = {
                        viewModel.soundEffects.playTapeClick()
                        viewModel.haptics.tap()
                    }
                )

                GameScreen.COOP_SETUP -> CoopSetupScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.BATTLE_HUB -> BattleHubScreen(
                    viewModel = viewModel
                )

                GameScreen.SOLO_SETUP -> SoloSetupScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.BATTLE_SOURCE -> BattleSourceScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.BATTLE_SCORING -> BattleScoringScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.BATTLE_SETUP -> BattleSetupScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.FREE_PLAY_SETUP -> FreePlaySetupScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )

                GameScreen.PASS_BOMB_COMPOSE -> PassBombComposeScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )

                GameScreen.TOPIC_WHEEL -> TopicWheelScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.DICE_ROLL -> DiceRollScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.PROMPT_AND_RECORD -> PromptAndRecordScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )

                GameScreen.PASS_DEVICE -> PassDeviceScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.TEAM_GUESS -> TeamGuessScreen(
                    state = state,
                    viewModel = viewModel
                )

                GameScreen.RESULT_SPLASH -> ResultSplashScreen(
                    state = state,
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedContent
                )

                GameScreen.COMEDY_REPLAY -> ComedyReplayScreen(
                    state = state,
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedContent
                )

                GameScreen.VICTORY -> VictoryScreen(
                    state = state,
                    viewModel = viewModel
                )

                // Backwards Karaoke (Choir Studio)
                GameScreen.KARAOKE_SOURCE -> KaraokeSourceScreen(viewModel = viewModel)
                GameScreen.KARAOKE_GENRE -> KaraokeGenreScreen(viewModel = viewModel)
                GameScreen.KARAOKE_LEAD -> KaraokeLeadScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )
                GameScreen.KARAOKE_PASS -> KaraokePassScreen(state = state, viewModel = viewModel)
                GameScreen.KARAOKE_SINGER -> KaraokeSingerScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )
                GameScreen.KARAOKE_MIXER -> KaraokeMixerScreen(state = state, viewModel = viewModel)

                // Tape Rot (Backwards Telephone)
                GameScreen.TAPE_ROT_SOURCE -> TapeRotSourceScreen(viewModel = viewModel)
                GameScreen.TAPE_ROT_ORIGIN -> TapeRotOriginScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )
                GameScreen.TAPE_ROT_PASS -> TapeRotPassScreen(state = state, viewModel = viewModel)
                GameScreen.TAPE_ROT_MIMIC -> TapeRotMimicScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )
                GameScreen.TAPE_ROT_REVEAL -> TapeRotRevealScreen(state = state, viewModel = viewModel)

                // 60-Second Blitz
                GameScreen.BLITZ_SETUP -> BlitzSetupScreen(state = state, viewModel = viewModel)
                GameScreen.BLITZ_PLAY -> BlitzPlayScreen(
                    state = state,
                    viewModel = viewModel,
                    onEnsureMicPermission = ::ensureMicPermission
                )
                GameScreen.BLITZ_SUMMARY -> BlitzSummaryScreen(state = state, viewModel = viewModel)
            }
        }
    }
}
