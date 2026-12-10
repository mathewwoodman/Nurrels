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
        viewModel.handleSystemBack()
    }

    AnimatedContent(
        targetState = state.screen,
        transitionSpec = {
            (fadeIn() + slideInHorizontally { it / 6 }) togetherWith
                (fadeOut() + slideOutHorizontally { -it / 6 })
        },
        label = "screenTransition"
    ) { screen ->
        when (screen) {
            GameScreen.SPLASH -> SplashScreen()

            GameScreen.HOME -> HomeScreen(
                demoStep = state.demoStep,
                onPlayDemo = { viewModel.playDemoExample() },
                onStopDemo = { viewModel.stopDemoExample() },
                onPlayCoop = { viewModel.openCoopSetup() },
                onPlayBattle = { viewModel.openBattleHub() },
                onPlayKaraoke = { viewModel.openKaraokeSource() },
                onPlayTapeRot = { viewModel.openTapeRotSource() },
                onPlayFreePlay = { viewModel.openFreePlaySetup() },
                onHapticTap = { viewModel.haptics.tap() }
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
                viewModel = viewModel
            )

            GameScreen.COMEDY_REPLAY -> ComedyReplayScreen(
                state = state,
                viewModel = viewModel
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
