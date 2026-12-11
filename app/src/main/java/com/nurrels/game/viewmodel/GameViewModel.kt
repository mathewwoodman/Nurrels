package com.nurrels.game.viewmodel

import android.app.Application
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nurrels.game.audio.AudioPlayer
import com.nurrels.game.audio.HapticEngine
import com.nurrels.game.audio.PhraseMatcher
import com.nurrels.game.audio.RecordedAudio
import com.nurrels.game.audio.SoundEffects
import com.nurrels.game.audio.SynthesizedAudio
import com.nurrels.game.audio.TtsManager
import com.nurrels.game.audio.VoiceRecorder
import com.nurrels.game.audio.WavProcessor
import com.nurrels.game.data.GameCategory
import com.nurrels.game.data.KaraokeGenre
import com.nurrels.game.data.KaraokeSong
import com.nurrels.game.data.KaraokeSongbook
import com.nurrels.game.data.WordBank
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

import android.content.Context

enum class GameScreen {
    SPLASH,
    WALKTHROUGH,
    HOME,
    COOP_SETUP,
    BATTLE_HUB,
    SOLO_SETUP,
    BATTLE_SOURCE,
    BATTLE_SCORING,
    BATTLE_SETUP,
    FREE_PLAY_SETUP,
    TOPIC_WHEEL,
    DICE_ROLL,
    PASS_BOMB_COMPOSE,
    PROMPT_AND_RECORD,
    PASS_DEVICE,
    TEAM_GUESS,
    RESULT_SPLASH,
    COMEDY_REPLAY,
    VICTORY,
    // Backwards Karaoke (Choir Studio)
    KARAOKE_SOURCE,
    KARAOKE_GENRE,
    KARAOKE_LEAD,
    KARAOKE_PASS,
    KARAOKE_SINGER,
    KARAOKE_MIXER,
    // Tape Rot (Backwards Telephone)
    TAPE_ROT_SOURCE,
    TAPE_ROT_ORIGIN,
    TAPE_ROT_PASS,
    TAPE_ROT_MIMIC,
    TAPE_ROT_REVEAL,
    // 60-Second Blitz
    BLITZ_SETUP,
    BLITZ_PLAY,
    BLITZ_SUMMARY
}

enum class GameMode {
    SOLO,
    COOP,
    BATTLE_1V1,
    BATTLE_TEAMS,
    FREE_PLAY,
    KARAOKE,
    TAPE_ROT,
    BLITZ
}

enum class PhraseSource {
    MIXTAPE,
    FREESTYLE
}

enum class BattleRule {
    TRADITIONAL,
    PASS_THE_BOMB
}

enum class PassReason {
    NEXT_PLAYER_COOP,
    NEXT_TURN_BATTLE,
    PASS_BOMB_TO_OPPONENT
}

data class Team(
    val id: Int,
    val name: String,
    val color: Color,
    val score: Int = 0
)

data class RoundRecord(
    val roundNumber: Int,
    val teamId: Int,
    val ownerName: String,
    val ownerColor: Color,
    val phrase: String,
    val won: Boolean,
    val solveTimeSec: Float?,
    val rawFile: File?,
    val flippedFile: File?
)

data class KaraokeTrack(
    val id: Int,
    val label: String,
    val isOriginal: Boolean,
    val color: Color,
    val forwardFile: File,
    val reverseFile: File,
    val waveform: List<Float>,
    val selectedForChoir: Boolean
)

data class TapeRotStep(
    val stepNumber: Int,
    val label: String,
    val color: Color,
    val forwardFile: File,
    val reverseFile: File,
    val waveform: List<Float>
)

data class GameUiState(
    val screen: GameScreen = GameScreen.SPLASH,
    val mode: GameMode = GameMode.BATTLE_TEAMS,

    // Solo & Co-op setup & persisted bests
    val soloTotalRounds: Int? = 10, // 1..20 or null (Endless)
    val soloBestScore: Int = 0,
    val soloBestStreak: Int = 0,
    val isNewSoloRecord: Boolean = false,
    val coopTotalRounds: Int? = 10, // 1..20 or null (Endless)
    val coopScore: Int = 0, // Shared score counter for Solo & Co-op
    val coopBestScore: Int = 0,
    val coopBestStreak: Int = 0,
    val isNewCoopRecord: Boolean = false,
    val streakCount: Int = 0,
    val bestStreak: Int = 0,

    // Battle setup (1v1 & Teams, Mixtape & Freestyle, Traditional & Pass the Bomb)
    val battleIsOneOnOne: Boolean = true,
    val phraseSource: PhraseSource = PhraseSource.MIXTAPE,
    val battleRule: BattleRule = BattleRule.TRADITIONAL,
    val playerOneName: String = "Player 1",
    val playerTwoName: String = "Player 2",
    val teams: List<Team> = defaultTeams(),
    val targetScore: Int? = 3, // 3, 5, or null (Endless)
    val currentTeamIndex: Int = 0,
    val roundNumber: Int = 1,
    val usedPhrases: Set<String> = emptySet(),

    // Pass the Bomb sub-round tracking
    val bombGuesserTeamIndex: Int = 1,
    val bombAttemptsUsed: Int = 0,
    val bombPointsEarnedThisRound: Int = 0,
    val bombDefuserName: String = "",
    val bombWasDefused: Boolean = false,
    val passReason: PassReason = PassReason.NEXT_PLAYER_COOP,
    val passSubtitle: String = "",

    // Current turn data
    val selectedCategory: GameCategory? = null,
    val rolledWordCount: Int? = null, // 1..4 words
    val secretPhrase: String = "",
    val hasKnownPhraseText: Boolean = true,
    val activeVoiceLabel: String = "",

    // Free Play input toggle (Freestyle Battle is always pure Speak)
    val ffaUseVoiceInput: Boolean = true,

    // Audio synthesis & recording state
    val isSynthesizing: Boolean = false,
    val synthError: String? = null,
    val promptForwardFile: File? = null,
    val promptReverseFile: File? = null,
    val promptForwardWave: List<Float> = emptyList(),
    val promptReverseWave: List<Float> = emptyList(),
    val playbackSpeed: Float = 1.0f,

    val isRecording: Boolean = false,
    val isProcessingRecording: Boolean = false,
    val recordingElapsedMs: Long = 0L,
    val liveWaveBars: List<Float> = emptyList(),
    val recordedAudio: RecordedAudio? = null,
    val recordError: String? = null,

    // Playback state
    val playingTag: String? = null,
    val playbackProgress: Float = 0f,

    // 30-second Guess Timer & Typing state
    val timerSecondsLeft: Int = 30,
    val timerRunning: Boolean = false,
    val timerStartedAtMs: Long = 0L,
    val solveTimeSec: Float? = null,
    val lastGuessFeedback: String? = null,
    val wrongGuessShakeTrigger: Int = 0,
    val lastRoundWon: Boolean = false,
    val timedOut: Boolean = false,
    val winnerTeam: Team? = null,
    val roundHistory: List<RoundRecord> = emptyList(),

    // Backwards Karaoke (Choir Studio) state
    val karaokeIsMixtape: Boolean = true,
    val karaokeGenre: KaraokeGenre? = null,
    val karaokeSong: KaraokeSong? = null,
    val karaokeTracks: List<KaraokeTrack> = emptyList(),
    val karaokePlayBackwards: Boolean = false,
    val karaokeIsMixing: Boolean = false,
    val karaokeMixedFile: File? = null,

    // Tape Rot (Backwards Telephone) state
    val tapeRotIsMixtape: Boolean = true,
    val tapeRotOriginPhrase: String = "",
    val tapeRotSteps: List<TapeRotStep> = emptyList(),
    val tapeRotPromptFile: File? = null,
    val tapeRotPromptWave: List<Float> = emptyList(),

    // 60-Second Blitz state
    val blitzDurationSec: Int = 60,
    val blitzSecondsLeft: Int = 60,
    val blitzScore: Int = 0,
    val blitzSkipped: Int = 0,
    val blitzBestScore: Int = 0,
    val isNewBlitzRecord: Boolean = false,
    val blitzHasRecordedCurrent: Boolean = false,

    // Interactive 6-second Rules Audio Demo (0 = idle, 1 = forwards, 2 = backwards)
    val demoStep: Int = 0,

    // First-launch 3-card interactive walkthrough & live mic try-it
    val hasSeenWalkthrough: Boolean = false,
    val walkthroughStep: Int = 0,
    val walkthroughSampleWaveFwd: List<Float> = emptyList(),
    val walkthroughSampleWaveRev: List<Float> = emptyList(),
    val walkthroughSampleLoading: Boolean = false,
    val walkthroughTryAudio: RecordedAudio? = null,

    // In-round guided step tracking (helps first-timers know to listen before mimicking)
    val hasListenedReverseThisRound: Boolean = false,
    val hasListenedTapeRotPrompt: Boolean = false,
    val hasListenedWalkthroughReverse: Boolean = false
) {
    val currentTeam: Team
        get() = teams.getOrElse(currentTeamIndex) { teams.first() }

    val bombGuesserTeam: Team
        get() = teams.getOrElse(bombGuesserTeamIndex) { teams.last() }

    val isPassTheBomb: Boolean
        get() = (mode == GameMode.BATTLE_1V1 || mode == GameMode.BATTLE_TEAMS) &&
            battleRule == BattleRule.PASS_THE_BOMB

    val isFreestyleBattle: Boolean
        get() = (mode == GameMode.BATTLE_1V1 || mode == GameMode.BATTLE_TEAMS) &&
            phraseSource == PhraseSource.FREESTYLE

    val activeTotalRounds: Int?
        get() = if (mode == GameMode.SOLO) soloTotalRounds else coopTotalRounds

    /**
     * Solo, Co-op, 1v1 Traditional, and Pass the Bomb opponents stay hidden;
     * Teams • Mixtape • Traditional reveals the phrase to the speaker for funnier attempts & crisp syllables!
     */
    val shouldHideAnswerOnPrompt: Boolean
        get() = !(mode == GameMode.BATTLE_TEAMS &&
            battleRule == BattleRule.TRADITIONAL &&
            phraseSource == PhraseSource.MIXTAPE)

    val currentSpeakerName: String
        get() = when {
            mode == GameMode.SOLO -> "You"
            mode == GameMode.COOP -> "Speaker"
            isPassTheBomb -> bombGuesserTeam.name
            mode == GameMode.BATTLE_1V1 || mode == GameMode.BATTLE_TEAMS -> currentTeam.name
            else -> "Speaker"
        }

    val currentGuesserName: String
        get() = when {
            mode == GameMode.SOLO -> "Your"
            mode == GameMode.COOP -> "Everyone"
            isPassTheBomb -> bombGuesserTeam.name
            mode == GameMode.BATTLE_1V1 || mode == GameMode.BATTLE_TEAMS -> currentTeam.name
            else -> "Everyone"
        }
}

fun defaultTeams(): List<Team> = listOf(
    Team(id = 0, name = "Team Neon", color = Color(0xFF00F5D4)),
    Team(id = 1, name = "Team Chaos", color = Color(0xFFFF3CAC))
)

val TEAM_PALETTE = listOf(
    Color(0xFF00F5D4),
    Color(0xFFFF3CAC),
    Color(0xFFFFD166),
    Color(0xFF9B5DE5)
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("slur_prefs", Context.MODE_PRIVATE)
    private val audioDir = File(application.cacheDir, "audio").apply { mkdirs() }
    private val historyDir = File(audioDir, "history").apply { mkdirs() }
    private val karaokeDir = File(audioDir, "karaoke").apply { mkdirs() }
    private val tapeRotDir = File(audioDir, "taperot").apply { mkdirs() }
    private val ttsManager = TtsManager(application)
    private val voiceRecorder = VoiceRecorder()
    private val audioPlayer = AudioPlayer()
    val soundEffects = SoundEffects()
    val haptics = HapticEngine(application)

    private fun loadSavedTeams(): List<Team> {
        val raw = prefs.getString("saved_teams", null)?.trim()
        if (raw.isNullOrEmpty()) return defaultTeams()
        val names = raw.split("||").map { it.trim() }.filter { it.isNotEmpty() }.take(4)
        if (names.size < 2) return defaultTeams()
        return names.mapIndexed { idx, name ->
            Team(id = idx, name = name, color = TEAM_PALETTE[idx % TEAM_PALETTE.size], score = 0)
        }
    }

    private fun saveSquadPrefs(p1: String, p2: String, teams: List<Team>) {
        prefs.edit()
            .putString("saved_p1", p1.ifBlank { "Player 1" })
            .putString("saved_p2", p2.ifBlank { "Player 2" })
            .putString("saved_teams", teams.joinToString("||") { it.name.trim().ifEmpty { "Team" } })
            .apply()
    }

    private val _uiState = MutableStateFlow(
        GameUiState(
            playerOneName = prefs.getString("saved_p1", null)?.takeIf { it.isNotBlank() } ?: "Player 1",
            playerTwoName = prefs.getString("saved_p2", null)?.takeIf { it.isNotBlank() } ?: "Player 2",
            teams = loadSavedTeams(),
            soloBestScore = prefs.getInt("solo_best_score", 0),
            soloBestStreak = prefs.getInt("solo_best_streak", 0),
            coopBestScore = prefs.getInt("coop_best_score", 0),
            coopBestStreak = prefs.getInt("coop_best_streak", 0),
            blitzBestScore = prefs.getInt("blitz_best_score", 0),
            hasSeenWalkthrough = prefs.getBoolean("has_seen_walkthrough", false)
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var autoAdvanceJob: Job? = null
    private var demoJob: Job? = null
    private var walkthroughSampleSynth: SynthesizedAudio? = null

    init {
        viewModelScope.launch {
            delay(1350)
            if (_uiState.value.screen == GameScreen.SPLASH) {
                haptics.pageTransition()
                if (!_uiState.value.hasSeenWalkthrough) {
                    openWalkthrough()
                } else {
                    _uiState.update { it.copy(screen = GameScreen.HOME) }
                }
            }
        }
        viewModelScope.launch {
            voiceRecorder.isRecording.collect { rec ->
                _uiState.update { it.copy(isRecording = rec) }
            }
        }
        viewModelScope.launch {
            voiceRecorder.elapsedMs.collect { ms ->
                _uiState.update { it.copy(recordingElapsedMs = ms) }
            }
        }
        viewModelScope.launch {
            voiceRecorder.liveBars.collect { bars ->
                _uiState.update { it.copy(liveWaveBars = bars) }
            }
        }
        viewModelScope.launch {
            audioPlayer.playingTag.collect { tag ->
                _uiState.update { it.copy(playingTag = tag) }
            }
        }
        viewModelScope.launch {
            audioPlayer.progress.collect { p ->
                _uiState.update { it.copy(playbackProgress = p) }
            }
        }
    }

    // --- Navigation ---

    fun goHome() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            GameUiState(
                screen = GameScreen.HOME,
                hasSeenWalkthrough = it.hasSeenWalkthrough,
                soloTotalRounds = it.soloTotalRounds,
                soloBestScore = it.soloBestScore,
                soloBestStreak = it.soloBestStreak,
                coopTotalRounds = it.coopTotalRounds,
                coopBestScore = it.coopBestScore,
                coopBestStreak = it.coopBestStreak,
                blitzDurationSec = it.blitzDurationSec,
                blitzBestScore = it.blitzBestScore,
                battleIsOneOnOne = it.battleIsOneOnOne,
                phraseSource = it.phraseSource,
                battleRule = it.battleRule,
                teams = it.teams.map { t -> t.copy(score = 0) },
                targetScore = it.targetScore,
                playerOneName = it.playerOneName,
                playerTwoName = it.playerTwoName
            )
        }
    }

    fun handleSystemBack() {
        val s = _uiState.value
        when (s.screen) {
            GameScreen.SOLO_SETUP,
            GameScreen.BLITZ_SETUP,
            GameScreen.BATTLE_SOURCE -> openBattleHub()
            GameScreen.BATTLE_SCORING -> {
                haptics.pageTransition()
                _uiState.update { it.copy(screen = GameScreen.BATTLE_SOURCE) }
            }
            GameScreen.BATTLE_SETUP -> {
                haptics.pageTransition()
                val prev = if (s.battleIsOneOnOne && s.phraseSource == PhraseSource.FREESTYLE) {
                    GameScreen.BATTLE_SOURCE
                } else {
                    GameScreen.BATTLE_SCORING
                }
                _uiState.update { it.copy(screen = prev) }
            }
            GameScreen.KARAOKE_GENRE,
            GameScreen.KARAOKE_LEAD -> openKaraokeSource()
            GameScreen.TAPE_ROT_ORIGIN -> openTapeRotSource()
            else -> goHome()
        }
    }

    fun openCoopSetup() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                screen = GameScreen.COOP_SETUP,
                winnerTeam = null
            )
        }
    }

    fun openBattleHub() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                screen = GameScreen.BATTLE_HUB,
                teams = it.teams.map { t -> t.copy(score = 0) },
                winnerTeam = null
            )
        }
    }

    fun openSoloSetup() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                screen = GameScreen.SOLO_SETUP,
                winnerTeam = null
            )
        }
    }

    fun selectBattlePlayers(oneOnOne: Boolean) {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                battleIsOneOnOne = oneOnOne,
                screen = GameScreen.BATTLE_SOURCE
            )
        }
    }

    fun selectBattlePhraseSource(source: PhraseSource) {
        haptics.pageTransition()
        _uiState.update { state ->
            if (state.battleIsOneOnOne && source == PhraseSource.FREESTYLE) {
                // Traditional isn't available in 1v1 Freestyle (you'd know what you recorded!)
                state.copy(
                    phraseSource = source,
                    battleRule = BattleRule.PASS_THE_BOMB,
                    screen = GameScreen.BATTLE_SETUP
                )
            } else {
                state.copy(
                    phraseSource = source,
                    screen = GameScreen.BATTLE_SCORING
                )
            }
        }
    }

    fun selectBattleScoring(rule: BattleRule) {
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                battleRule = rule,
                screen = GameScreen.BATTLE_SETUP
            )
        }
    }

    fun openFreePlaySetup() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                screen = GameScreen.FREE_PLAY_SETUP,
                mode = GameMode.FREE_PLAY,
                selectedCategory = null,
                rolledWordCount = null,
                secretPhrase = "",
                hasKnownPhraseText = false,
                recordError = null,
                synthError = null
            )
        }
    }

    // --- Solo & Co-op Setup ---

    fun setSoloTotalRounds(rounds: Int?) {
        haptics.tap()
        val clamped = rounds?.coerceIn(1, 20)
        _uiState.update { it.copy(soloTotalRounds = clamped) }
    }

    fun startSoloMatch() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        clearHistoryFiles()
        haptics.pageTransition()
        _uiState.update { state ->
            state.copy(
                mode = GameMode.SOLO,
                phraseSource = PhraseSource.MIXTAPE,
                battleRule = BattleRule.TRADITIONAL,
                coopScore = 0,
                isNewSoloRecord = false,
                streakCount = 0,
                bestStreak = 0,
                currentTeamIndex = 0,
                roundNumber = 1,
                usedPhrases = emptySet(),
                winnerTeam = null,
                selectedCategory = null,
                rolledWordCount = null,
                roundHistory = emptyList(),
                screen = GameScreen.TOPIC_WHEEL
            )
        }
    }

    fun setCoopTotalRounds(rounds: Int?) {
        haptics.tap()
        val clamped = rounds?.coerceIn(1, 20)
        _uiState.update { it.copy(coopTotalRounds = clamped) }
    }

    fun startCoopMatch() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        clearHistoryFiles()
        haptics.pageTransition()
        _uiState.update { state ->
            state.copy(
                mode = GameMode.COOP,
                phraseSource = PhraseSource.MIXTAPE,
                battleRule = BattleRule.TRADITIONAL,
                coopScore = 0,
                isNewCoopRecord = false,
                streakCount = 0,
                bestStreak = 0,
                currentTeamIndex = 0,
                roundNumber = 1,
                usedPhrases = emptySet(),
                winnerTeam = null,
                selectedCategory = null,
                rolledWordCount = null,
                roundHistory = emptyList(),
                screen = GameScreen.TOPIC_WHEEL
            )
        }
    }

    // --- Battle Roster & Target Setup ---

    fun updatePlayerOneName(name: String) {
        _uiState.update { state ->
            saveSquadPrefs(name, state.playerTwoName, state.teams)
            state.copy(playerOneName = name)
        }
    }

    fun updatePlayerTwoName(name: String) {
        _uiState.update { state ->
            saveSquadPrefs(state.playerOneName, name, state.teams)
            state.copy(playerTwoName = name)
        }
    }

    fun updateTeamName(teamId: Int, name: String) {
        _uiState.update { state ->
            val updated = state.teams.map { if (it.id == teamId) it.copy(name = name) else it }
            saveSquadPrefs(state.playerOneName, state.playerTwoName, updated)
            state.copy(teams = updated)
        }
    }

    fun addTeam() {
        haptics.tap()
        _uiState.update { state ->
            if (state.teams.size >= 4) return@update state
            val nextId = (state.teams.maxOfOrNull { it.id } ?: 0) + 1
            val defaultNames = listOf("Team Neon", "Team Chaos", "Team Turbo", "Team Slur")
            val nextColor = TEAM_PALETTE[state.teams.size % TEAM_PALETTE.size]
            val nextName = defaultNames.getOrElse(state.teams.size) { "Team ${state.teams.size + 1}" }
            val updated = state.teams + Team(nextId, nextName, nextColor)
            saveSquadPrefs(state.playerOneName, state.playerTwoName, updated)
            state.copy(teams = updated)
        }
    }

    fun removeTeam(teamId: Int) {
        haptics.tap()
        _uiState.update { state ->
            if (state.teams.size <= 2) return@update state
            val updated = state.teams.filterNot { it.id == teamId }
            saveSquadPrefs(state.playerOneName, state.playerTwoName, updated)
            state.copy(teams = updated)
        }
    }

    fun setTargetScore(target: Int?) {
        haptics.tap()
        _uiState.update { it.copy(targetScore = target) }
    }

    fun startBattleMatch() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        clearHistoryFiles()
        haptics.pageTransition()
        _uiState.update { state ->
            val p1 = state.playerOneName.trim().ifEmpty { "Player 1" }
            val p2 = state.playerTwoName.trim().ifEmpty { "Player 2" }
            val persistedTeams = if (state.battleIsOneOnOne) {
                state.teams
            } else {
                state.teams.mapIndexed { idx, team ->
                    team.copy(name = team.name.trim().ifEmpty { "Team ${idx + 1}" }, score = 0)
                }
            }
            saveSquadPrefs(p1, p2, persistedTeams)
            val chosenTeams = if (state.battleIsOneOnOne) {
                listOf(
                    Team(0, p1, Color(0xFF00F5D4), 0),
                    Team(1, p2, Color(0xFFFF3CAC), 0)
                )
            } else {
                persistedTeams
            }
            val chosenMode = if (state.battleIsOneOnOne) GameMode.BATTLE_1V1 else GameMode.BATTLE_TEAMS
            val effectiveRule = if (state.battleIsOneOnOne && state.phraseSource == PhraseSource.FREESTYLE) {
                BattleRule.PASS_THE_BOMB
            } else {
                state.battleRule
            }
            val firstScreen = if (state.phraseSource == PhraseSource.FREESTYLE) {
                GameScreen.PASS_BOMB_COMPOSE
            } else {
                GameScreen.TOPIC_WHEEL
            }
            state.copy(
                mode = chosenMode,
                battleRule = effectiveRule,
                ffaUseVoiceInput = true,
                teams = chosenTeams,
                streakCount = 0,
                bestStreak = 0,
                currentTeamIndex = 0,
                bombGuesserTeamIndex = 1 % chosenTeams.size,
                bombAttemptsUsed = 0,
                bombPointsEarnedThisRound = 0,
                bombDefuserName = "",
                bombWasDefused = false,
                roundNumber = 1,
                usedPhrases = emptySet(),
                winnerTeam = null,
                selectedCategory = null,
                rolledWordCount = null,
                secretPhrase = "",
                hasKnownPhraseText = state.phraseSource == PhraseSource.MIXTAPE,
                roundHistory = emptyList(),
                screen = firstScreen
            )
        }
    }

    // --- Topic Wheel (AUTO-ADVANCES directly to Dice Roll!) ---

    fun onTopicLanded(category: GameCategory) {
        soundEffects.playLandChime()
        haptics.landThump()
        _uiState.update { it.copy(selectedCategory = category) }

        autoAdvanceJob?.cancel()
        autoAdvanceJob = viewModelScope.launch {
            delay(1050)
            if (_uiState.value.screen == GameScreen.TOPIC_WHEEL) {
                soundEffects.playTapeClick()
                haptics.pageTransition()
                _uiState.update {
                    it.copy(
                        rolledWordCount = null,
                        screen = GameScreen.DICE_ROLL
                    )
                }
            }
        }
    }

    fun skipTopicAutoAdvance() {
        autoAdvanceJob?.cancel()
        if (_uiState.value.screen == GameScreen.TOPIC_WHEEL && _uiState.value.selectedCategory != null) {
            soundEffects.playTapeClick()
            haptics.tap()
            _uiState.update {
                it.copy(
                    rolledWordCount = null,
                    screen = GameScreen.DICE_ROLL
                )
            }
        }
    }

    // --- Dice Roll (1..4 words with Golden 1 & Flaming Devil 4!) ---

    fun onDiceRolled(wordCount: Int) {
        when (wordCount) {
            1 -> {
                soundEffects.playHeavenlyChime()
                haptics.goldenOne()
            }
            4 -> {
                soundEffects.playDevilRumble()
                haptics.devilSix()
            }
            else -> {
                soundEffects.playLandChime()
                haptics.landThump()
            }
        }

        val state = _uiState.value
        val category = state.selectedCategory ?: WordBank.categories.first()
        val phrase = WordBank.pickPhrase(category, wordCount, state.usedPhrases)

        _uiState.update {
            it.copy(
                rolledWordCount = wordCount,
                secretPhrase = phrase,
                hasKnownPhraseText = true,
                usedPhrases = it.usedPhrases + phrase.lowercase(),
                isSynthesizing = true,
                synthError = null,
                promptForwardFile = null,
                promptReverseFile = null,
                activeVoiceLabel = ""
            )
        }

        synthesizePhrase(phrase)
    }

    fun proceedToPromptAndRecord() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        val state = _uiState.value
        if (state.isPassTheBomb) {
            // Mixtape + Pass the Bomb: AI phrase is armed -> pass to first opponent to hear reverse, mimic & guess!
            soundEffects.playPop()
            val firstOppIdx = (state.currentTeamIndex + 1) % state.teams.size
            _uiState.update {
                it.copy(
                    recordedAudio = null,
                    recordError = null,
                    liveWaveBars = emptyList(),
                    recordingElapsedMs = 0L,
                    playbackSpeed = 1.0f,
                    bombGuesserTeamIndex = firstOppIdx,
                    bombAttemptsUsed = 0,
                    bombPointsEarnedThisRound = 0,
                    bombDefuserName = "",
                    bombWasDefused = false,
                    passReason = PassReason.PASS_BOMB_TO_OPPONENT,
                    passSubtitle = "${it.currentTeam.name} armed the bomb — hear it backwards, mimic it & crack it!",
                    screen = GameScreen.PASS_DEVICE
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    recordedAudio = null,
                    recordError = null,
                    liveWaveBars = emptyList(),
                    recordingElapsedMs = 0L,
                    playbackSpeed = 1.0f,
                    screen = GameScreen.PROMPT_AND_RECORD
                )
            }
        }
    }

    private fun synthesizePhrase(phrase: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSynthesizing = true, synthError = null) }
            val result = ttsManager.synthesizePhrase(phrase, audioDir)
            result.fold(
                onSuccess = { audio: SynthesizedAudio ->
                    _uiState.update {
                        it.copy(
                            isSynthesizing = false,
                            synthError = null,
                            promptForwardFile = audio.forwardFile,
                            promptReverseFile = audio.reverseFile,
                            promptForwardWave = audio.forwardWaveform,
                            promptReverseWave = audio.reverseWaveform,
                            activeVoiceLabel = audio.voiceLabel
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSynthesizing = false,
                            synthError = err.message ?: "Could not synthesize voice"
                        )
                    }
                }
            )
        }
    }

    fun retrySynthesis() {
        haptics.tap()
        val phrase = _uiState.value.secretPhrase
        if (phrase.isNotBlank()) synthesizePhrase(phrase)
    }

    // --- Free Play Flow (always unified backwards-mimic loop!) ---

    fun setFreeForAllInputMode(useVoice: Boolean) {
        stopAllAudioAndTimers()
        haptics.tap()
        _uiState.update {
            it.copy(
                ffaUseVoiceInput = useVoice,
                recordError = null,
                synthError = null
            )
        }
    }

    fun startFfaTypedPhrase(phrase: String) {
        val clean = phrase.trim()
        if (clean.isEmpty()) return
        stopAllAudioAndTimers()
        clearTurnAudioState()
        haptics.tap()

        _uiState.update {
            it.copy(
                secretPhrase = clean,
                hasKnownPhraseText = true,
                isSynthesizing = true,
                synthError = null
            )
        }

        viewModelScope.launch {
            val result = ttsManager.synthesizePhrase(clean, audioDir)
            result.fold(
                onSuccess = { audio ->
                    haptics.pageTransition()
                    _uiState.update { state ->
                        state.copy(
                            isSynthesizing = false,
                            promptForwardFile = audio.forwardFile,
                            promptReverseFile = audio.reverseFile,
                            promptForwardWave = audio.forwardWaveform,
                            promptReverseWave = audio.reverseWaveform,
                            activeVoiceLabel = audio.voiceLabel,
                            playbackSpeed = 1.0f,
                            screen = GameScreen.PROMPT_AND_RECORD
                        )
                    }
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(
                            isSynthesizing = false,
                            synthError = err.message ?: "TTS unavailable"
                        )
                    }
                }
            )
        }
    }

    fun startFfaVoiceRecording() {
        if (_uiState.value.isProcessingRecording || _uiState.value.isRecording) return
        stopAllAudioAndTimers()
        _uiState.update { it.copy(recordError = null) }
        haptics.recordStart()
        if (!voiceRecorder.startRecording()) {
            _uiState.update { it.copy(recordError = "Couldn't access microphone — check permission.") }
        }
    }

    fun stopFfaVoiceRecording() {
        if (!_uiState.value.isRecording) {
            return
        }
        _uiState.update { it.copy(isProcessingRecording = true) }
        viewModelScope.launch {
            val res = voiceRecorder.stopAndProcess(
                outputDir = audioDir,
                rawFileName = "ffa_source_forward.wav",
                flippedFileName = "ffa_source_reverse.wav"
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playPop()
                    haptics.pageTransition()
                    _uiState.update { state ->
                        if (state.isPassTheBomb) {
                            val firstOppIdx = (state.currentTeamIndex + 1) % state.teams.size
                            state.copy(
                                isProcessingRecording = false,
                                secretPhrase = "",
                                hasKnownPhraseText = false,
                                promptForwardFile = rec.rawFile,
                                promptReverseFile = rec.flippedFile,
                                promptForwardWave = rec.rawWaveform,
                                promptReverseWave = rec.flippedWaveform,
                                activeVoiceLabel = state.currentTeam.name,
                                recordedAudio = null,
                                playbackSpeed = 1.0f,
                                bombGuesserTeamIndex = firstOppIdx,
                                bombAttemptsUsed = 0,
                                bombPointsEarnedThisRound = 0,
                                bombDefuserName = "",
                                bombWasDefused = false,
                                passReason = PassReason.PASS_BOMB_TO_OPPONENT,
                                passSubtitle = "${state.currentTeam.name} set the bomb — hear it backwards, mimic it & crack it!",
                                screen = GameScreen.PASS_DEVICE
                            )
                        } else {
                            state.copy(
                                isProcessingRecording = false,
                                secretPhrase = "",
                                hasKnownPhraseText = false,
                                promptForwardFile = rec.rawFile,
                                promptReverseFile = rec.flippedFile,
                                promptForwardWave = rec.rawWaveform,
                                promptReverseWave = rec.flippedWaveform,
                                activeVoiceLabel = "Your Voice",
                                recordedAudio = null,
                                playbackSpeed = 1.0f,
                                screen = GameScreen.PROMPT_AND_RECORD
                            )
                        }
                    }
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            recordError = err.message ?: "Hold while speaking!"
                        )
                    }
                }
            )
        }
    }

    // --- Hold-to-Record on Merged Prompt + Record Screen ---

    fun startHoldRecordBackwards() {
        if (_uiState.value.isProcessingRecording || _uiState.value.isRecording) return
        audioPlayer.stop()
        _uiState.update { it.copy(recordError = null) }
        haptics.recordStart()
        if (!voiceRecorder.startRecording()) {
            _uiState.update { it.copy(recordError = "Microphone could not start. Check audio permission.") }
        }
    }

    fun releaseHoldRecordBackwards() {
        if (!_uiState.value.isRecording) {
            return
        }
        _uiState.update { it.copy(isProcessingRecording = true) }
        viewModelScope.launch {
            val snapshot = _uiState.value
            val useHistoryDir = snapshot.mode != GameMode.FREE_PLAY
            val tagNum = snapshot.roundHistory.size + 1
            val targetDir = if (useHistoryDir) historyDir else audioDir
            val rawName = if (useHistoryDir) "round_${tagNum}_slur.wav" else "player_slur_raw.wav"
            val flipName = if (useHistoryDir) "round_${tagNum}_flipped.wav" else "player_flipped_forward.wav"

            val res = voiceRecorder.stopAndProcess(
                outputDir = targetDir,
                rawFileName = rawName,
                flippedFileName = flipName
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playTapeWhirr()
                    haptics.pageTransition()
                    _uiState.update { state ->
                        state.copy(
                            isProcessingRecording = false,
                            recordedAudio = rec,
                            recordError = null,
                            timerSecondsLeft = 30,
                            timerRunning = false,
                            timerStartedAtMs = 0L,
                            solveTimeSec = null,
                            lastGuessFeedback = null,
                            lastRoundWon = false,
                            timedOut = false,
                            playbackSpeed = 1.0f,
                            screen = GameScreen.TEAM_GUESS
                        )
                    }
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            recordError = err.message ?: "Hold while speaking!"
                        )
                    }
                }
            )
        }
    }

    fun cancelActiveRecording() {
        voiceRecorder.cancelRecording()
        soundEffects.playTapeClick()
        haptics.tap()
        _uiState.update {
            it.copy(
                isProcessingRecording = false,
                recordError = null
            )
        }
    }

    // --- Playback Controls (Every tap plays from 0:00, cutting off any current playthrough!) ---

    fun setPlaybackSpeed(speed: Float) {
        soundEffects.playTapeClick()
        haptics.tap()
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun togglePlayPromptReverse() {
        soundEffects.playTapeClick()
        haptics.tap()
        val state = _uiState.value
        _uiState.update { it.copy(hasListenedReverseThisRound = true) }
        state.promptReverseFile?.let { file ->
            audioPlayer.play(file, "prompt_rev", speed = state.playbackSpeed)
        }
    }

    fun togglePlayHowItShouldHaveSounded() {
        soundEffects.playTapeClick()
        haptics.tap()
        val state = _uiState.value
        // Free Play & Freestyle Battle -> REVEAL ANSWER plays the original forward voice recording;
        // Mixtape modes -> plays the AI reversed clip!
        val file = if (state.mode == GameMode.FREE_PLAY || state.isFreestyleBattle) {
            state.promptForwardFile
        } else {
            state.promptReverseFile
        }
        file?.let { audioPlayer.play(it, "should_sound", speed = 1.0f) }
    }

    fun togglePlayPromptForwardReplay() {
        soundEffects.playTapeClick()
        haptics.tap()
        _uiState.value.promptForwardFile?.let { file ->
            audioPlayer.play(file, "should_sound_fwd", speed = 1.0f)
        }
    }

    fun togglePlayFlippedForTeam() {
        soundEffects.playTapeClick()
        haptics.tap()
        val state = _uiState.value
        if (state.screen == GameScreen.TEAM_GUESS && !state.timerRunning) {
            startGuessTimer()
        }
        state.recordedAudio?.flippedFile?.let { file ->
            audioPlayer.play(file, "team_flipped", speed = state.playbackSpeed)
        }
    }

    fun togglePlayRawSlur() {
        soundEffects.playTapeClick()
        haptics.tap()
        val state = _uiState.value
        state.recordedAudio?.rawFile?.let { file ->
            audioPlayer.play(file, "comedy_raw", speed = 1.0f)
        }
    }

    fun playSavedClip(file: File?, tag: String) {
        soundEffects.playTapeClick()
        haptics.tap()
        if (file == null || !file.exists()) return
        audioPlayer.play(file, tag, speed = 1.0f)
    }

    // --- 30-Second Guess Timer & Typed Guessing ---

    private fun startGuessTimer() {
        timerJob?.cancel()
        val startMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                timerRunning = true,
                timerStartedAtMs = startMs,
                timerSecondsLeft = 30
            )
        }
        timerJob = viewModelScope.launch {
            var remaining = 30
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining -= 1
                _uiState.update { it.copy(timerSecondsLeft = remaining) }
                if (remaining in 1..5) {
                    soundEffects.playCountdownTick(urgent = remaining <= 2)
                    haptics.countdownPulse(urgent = remaining <= 2)
                }
            }
            if (isActive && _uiState.value.screen == GameScreen.TEAM_GUESS) {
                handleGuessOutcome(guessSucceeded = false, timedOut = true)
            }
        }
    }

    fun submitTypedGuess(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val state = _uiState.value

        if (!state.hasKnownPhraseText || state.secretPhrase.isBlank()) {
            haptics.tap()
            _uiState.update {
                it.copy(lastGuessFeedback = "Guessed \"$clean\" — use Got It or Nope below!")
            }
            return
        }

        val match = PhraseMatcher.matchGuess(state.secretPhrase, listOf(clean))
        if (match.isMatch) {
            handleGuessOutcome(guessSucceeded = true, timedOut = false)
        } else {
            soundEffects.playFailBuzzer()
            haptics.wrongBuzz()
            _uiState.update {
                it.copy(
                    lastGuessFeedback = "Not \"$clean\" — keep guessing!",
                    wrongGuessShakeTrigger = it.wrongGuessShakeTrigger + 1
                )
            }
        }
    }

    fun giveUpRound() {
        handleGuessOutcome(guessSucceeded = false, timedOut = false)
    }

    fun judgeRoundManually(won: Boolean) {
        handleGuessOutcome(guessSucceeded = won, timedOut = false)
    }

    private fun handleGuessOutcome(guessSucceeded: Boolean, timedOut: Boolean) {
        val state = _uiState.value
        if (state.isPassTheBomb) {
            if (guessSucceeded) {
                // Round stops IMMEDIATELY the moment ANY team guesses right!
                // Setter keeps any points earned from earlier failed teams in this bomb round.
                val defuserName = state.bombGuesserTeam.name
                _uiState.update { it.copy(bombDefuserName = defuserName) }
                resolveRound(
                    ownerWon = state.bombPointsEarnedThisRound > 0,
                    timedOut = false,
                    bombDefused = true
                )
            } else {
                // This opposing team FAILED -> Setter IMMEDIATELY earns +1 point!
                val failedTeam = state.bombGuesserTeam
                val updatedTeams = state.teams.mapIndexed { idx, team ->
                    if (idx == state.currentTeamIndex) team.copy(score = team.score + 1) else team
                }
                val nextPoints = state.bombPointsEarnedThisRound + 1
                val totalOpponents = (state.teams.size - 1).coerceAtLeast(1)

                if (state.bombAttemptsUsed + 1 < totalOpponents) {
                    // Save this failed attempt in history & pass the SAME reversed bomb to the next opposing team!
                    stopAllAudioAndTimers()
                    soundEffects.playFailBuzzer()
                    haptics.pageTransition()
                    val attemptRecord = RoundRecord(
                        roundNumber = state.roundNumber,
                        teamId = state.currentTeam.id,
                        ownerName = "${state.currentTeam.name} vs ${failedTeam.name} • 💣 +1",
                        ownerColor = state.currentTeam.color,
                        phrase = state.secretPhrase.ifBlank { "Freestyle Bomb" },
                        won = true,
                        solveTimeSec = null,
                        rawFile = state.recordedAudio?.rawFile,
                        flippedFile = state.recordedAudio?.flippedFile
                    )
                    var nextGuesser = (state.bombGuesserTeamIndex + 1) % state.teams.size
                    if (nextGuesser == state.currentTeamIndex) {
                        nextGuesser = (nextGuesser + 1) % state.teams.size
                    }
                    _uiState.update {
                        it.copy(
                            teams = updatedTeams,
                            bombPointsEarnedThisRound = nextPoints,
                            bombGuesserTeamIndex = nextGuesser,
                            bombAttemptsUsed = it.bombAttemptsUsed + 1,
                            roundHistory = it.roundHistory + attemptRecord,
                            recordedAudio = null,
                            timerSecondsLeft = 30,
                            timerRunning = false,
                            timerStartedAtMs = 0L,
                            lastGuessFeedback = null,
                            playbackSpeed = 1.0f,
                            passReason = PassReason.PASS_BOMB_TO_OPPONENT,
                            passSubtitle = "💣 +1 to ${it.currentTeam.name}! ${failedTeam.name} missed — mimic & defuse!",
                            screen = GameScreen.PASS_DEVICE
                        )
                    }
                } else {
                    // Final opposing team ALSO failed — Setter takes the last +1 and bomb round ends!
                    _uiState.update {
                        it.copy(
                            teams = updatedTeams,
                            bombPointsEarnedThisRound = nextPoints,
                            bombDefuserName = ""
                        )
                    }
                    resolveRound(ownerWon = true, timedOut = timedOut, bombDefused = false)
                }
            }
        } else {
            resolveRound(ownerWon = guessSucceeded, timedOut = timedOut, bombDefused = false)
        }
    }

    private fun resolveRound(ownerWon: Boolean, timedOut: Boolean, bombDefused: Boolean) {
        val stateBefore = _uiState.value
        val elapsedSec = if (stateBefore.timerStartedAtMs > 0L && (ownerWon || bombDefused)) {
            ((System.currentTimeMillis() - stateBefore.timerStartedAtMs) / 1000f).coerceIn(0.4f, 30.0f)
        } else null

        stopAllAudioAndTimers()
        if (ownerWon || bombDefused) {
            soundEffects.playSuccessFanfare()
            haptics.winCelebration()
        } else {
            soundEffects.playFailBuzzer()
            haptics.wrongBuzz()
        }

        _uiState.update { state ->
            val nextStreak = if (!state.isPassTheBomb && ownerWon) state.streakCount + 1 else 0
            val nextBest = maxOf(state.bestStreak, nextStreak)
            val nextCoopScore = if (ownerWon && (state.mode == GameMode.COOP || state.mode == GameMode.SOLO)) {
                state.coopScore + 1
            } else {
                state.coopScore
            }

            // Note: In Pass the Bomb, Setter's score was already incremented +1 per failed team!
            val updatedTeams = if (
                !state.isPassTheBomb &&
                ownerWon &&
                (state.mode == GameMode.BATTLE_1V1 || state.mode == GameMode.BATTLE_TEAMS)
            ) {
                state.teams.mapIndexed { idx, team ->
                    if (idx == state.currentTeamIndex) team.copy(score = team.score + 1) else team
                }
            } else {
                state.teams
            }

            val isSoloFinished = state.mode == GameMode.SOLO &&
                state.soloTotalRounds != null &&
                state.roundNumber >= state.soloTotalRounds

            val isCoopFinished = state.mode == GameMode.COOP &&
                state.coopTotalRounds != null &&
                state.roundNumber >= state.coopTotalRounds

            val battleWinner = if (
                state.targetScore != null &&
                (state.mode == GameMode.BATTLE_1V1 || state.mode == GameMode.BATTLE_TEAMS)
            ) {
                updatedTeams.firstOrNull { it.score >= state.targetScore }
            } else null

            var newSoloBestScore = state.soloBestScore
            var newSoloBestStreak = state.soloBestStreak
            var newSoloRecord = state.isNewSoloRecord
            if (state.mode == GameMode.SOLO) {
                if (nextCoopScore > state.soloBestScore) {
                    newSoloBestScore = nextCoopScore
                    newSoloRecord = true
                    prefs.edit().putInt("solo_best_score", newSoloBestScore).apply()
                }
                if (nextBest > state.soloBestStreak) {
                    newSoloBestStreak = nextBest
                    prefs.edit().putInt("solo_best_streak", newSoloBestStreak).apply()
                }
            }

            var newCoopBestScore = state.coopBestScore
            var newCoopBestStreak = state.coopBestStreak
            var newCoopRecord = state.isNewCoopRecord
            if (state.mode == GameMode.COOP) {
                if (nextCoopScore > state.coopBestScore) {
                    newCoopBestScore = nextCoopScore
                    newCoopRecord = true
                    prefs.edit().putInt("coop_best_score", newCoopBestScore).apply()
                }
                if (nextBest > state.coopBestStreak) {
                    newCoopBestStreak = nextBest
                    prefs.edit().putInt("coop_best_streak", newCoopBestStreak).apply()
                }
            }

            val updatedHistory = if (state.mode != GameMode.FREE_PLAY) {
                val ownerTeam = state.currentTeam
                val ownerName = when {
                    state.mode == GameMode.SOLO -> "Round ${state.roundNumber}"
                    state.mode == GameMode.COOP -> "Round ${state.roundNumber}"
                    state.isPassTheBomb && bombDefused -> "${state.bombGuesserTeam.name} • 🛡️ DEFUSED"
                    state.isPassTheBomb -> "${ownerTeam.name} vs ${state.bombGuesserTeam.name} • 💣 +1"
                    else -> ownerTeam.name
                }
                val ownerColor = when {
                    state.mode == GameMode.SOLO -> Color(0xFFFFD166)
                    state.mode == GameMode.COOP -> Color(0xFF00F5D4)
                    state.isPassTheBomb && bombDefused -> state.bombGuesserTeam.color
                    else -> ownerTeam.color
                }
                state.roundHistory + RoundRecord(
                    roundNumber = state.roundNumber,
                    teamId = if (state.mode == GameMode.COOP || state.mode == GameMode.SOLO) 0 else ownerTeam.id,
                    ownerName = ownerName,
                    ownerColor = ownerColor,
                    phrase = state.secretPhrase.ifBlank { if (state.isPassTheBomb) "Freestyle Bomb" else "Freestyle Clip" },
                    won = if (state.isPassTheBomb) !bombDefused else ownerWon,
                    solveTimeSec = elapsedSec,
                    rawFile = state.recordedAudio?.rawFile,
                    flippedFile = state.recordedAudio?.flippedFile
                )
            } else {
                state.roundHistory
            }

            val winner = when {
                isSoloFinished -> Team(0, "Solo Run", Color(0xFFFFD166), nextCoopScore)
                isCoopFinished -> Team(0, "Group Co-op", Color(0xFF00F5D4), nextCoopScore)
                else -> battleWinner
            }

            state.copy(
                teams = updatedTeams,
                coopScore = nextCoopScore,
                soloBestScore = newSoloBestScore,
                soloBestStreak = newSoloBestStreak,
                isNewSoloRecord = newSoloRecord,
                coopBestScore = newCoopBestScore,
                coopBestStreak = newCoopBestStreak,
                isNewCoopRecord = newCoopRecord,
                streakCount = nextStreak,
                bestStreak = nextBest,
                solveTimeSec = elapsedSec,
                lastRoundWon = ownerWon,
                bombWasDefused = bombDefused,
                timedOut = timedOut,
                winnerTeam = winner,
                roundHistory = updatedHistory,
                playbackSpeed = 1.0f,
                screen = GameScreen.RESULT_SPLASH
            )
        }

        // Auto-settle from the giant 1.6s full-screen reveal splash into the Comedy Replay page
        autoAdvanceJob?.cancel()
        autoAdvanceJob = viewModelScope.launch {
            delay(1650L)
            if (_uiState.value.screen == GameScreen.RESULT_SPLASH) {
                haptics.pageTransition()
                _uiState.update { it.copy(screen = GameScreen.COMEDY_REPLAY) }
            }
        }
    }

    fun skipResultSplashNow() {
        autoAdvanceJob?.cancel()
        if (_uiState.value.screen == GameScreen.RESULT_SPLASH) {
            haptics.pageTransition()
            _uiState.update { it.copy(screen = GameScreen.COMEDY_REPLAY) }
        }
    }

    /**
     * Retroactively awards the point on a Missed round ("Count It! • House Rules")
     * so mobile typos or strict phrasing never ruin a funny round at a party.
     */
    fun markHouseRuleWin() {
        val stateBefore = _uiState.value
        if (stateBefore.lastRoundWon || stateBefore.isPassTheBomb || stateBefore.mode == GameMode.FREE_PLAY) return
        if (!stateBefore.hasKnownPhraseText || stateBefore.secretPhrase.isBlank()) return

        soundEffects.playSuccessFanfare()
        haptics.winCelebration()

        _uiState.update { state ->
            val nextStreak = state.streakCount + 1
            val nextBest = maxOf(state.bestStreak, nextStreak)
            val nextCoopScore = if (state.mode == GameMode.COOP || state.mode == GameMode.SOLO) {
                state.coopScore + 1
            } else state.coopScore

            val updatedTeams = if (state.mode == GameMode.BATTLE_1V1 || state.mode == GameMode.BATTLE_TEAMS) {
                state.teams.mapIndexed { idx, team ->
                    if (idx == state.currentTeamIndex) team.copy(score = team.score + 1) else team
                }
            } else state.teams

            var newSoloBestScore = state.soloBestScore
            var newSoloBestStreak = state.soloBestStreak
            var newSoloRecord = state.isNewSoloRecord
            if (state.mode == GameMode.SOLO) {
                if (nextCoopScore > state.soloBestScore) {
                    newSoloBestScore = nextCoopScore
                    newSoloRecord = true
                    prefs.edit().putInt("solo_best_score", newSoloBestScore).apply()
                }
                if (nextBest > state.soloBestStreak) {
                    newSoloBestStreak = nextBest
                    prefs.edit().putInt("solo_best_streak", newSoloBestStreak).apply()
                }
            }

            var newCoopBestScore = state.coopBestScore
            var newCoopBestStreak = state.coopBestStreak
            var newCoopRecord = state.isNewCoopRecord
            if (state.mode == GameMode.COOP) {
                if (nextCoopScore > state.coopBestScore) {
                    newCoopBestScore = nextCoopScore
                    newCoopRecord = true
                    prefs.edit().putInt("coop_best_score", newCoopBestScore).apply()
                }
                if (nextBest > state.coopBestStreak) {
                    newCoopBestStreak = nextBest
                    prefs.edit().putInt("coop_best_streak", newCoopBestStreak).apply()
                }
            }

            val updatedHistory = if (state.roundHistory.isNotEmpty()) {
                val lastIdx = state.roundHistory.lastIndex
                state.roundHistory.mapIndexed { idx, rec ->
                    if (idx == lastIdx) rec.copy(won = true) else rec
                }
            } else state.roundHistory

            val isSoloFinished = state.mode == GameMode.SOLO &&
                state.soloTotalRounds != null &&
                state.roundNumber >= state.soloTotalRounds

            val isCoopFinished = state.mode == GameMode.COOP &&
                state.coopTotalRounds != null &&
                state.roundNumber >= state.coopTotalRounds

            val battleWinner = if (
                state.targetScore != null &&
                (state.mode == GameMode.BATTLE_1V1 || state.mode == GameMode.BATTLE_TEAMS)
            ) {
                updatedTeams.firstOrNull { it.score >= state.targetScore }
            } else null

            val winner = when {
                isSoloFinished -> Team(0, "Solo Run", Color(0xFFFFD166), nextCoopScore)
                isCoopFinished -> Team(0, "Group Co-op", Color(0xFF00F5D4), nextCoopScore)
                else -> battleWinner
            }

            state.copy(
                teams = updatedTeams,
                coopScore = nextCoopScore,
                soloBestScore = newSoloBestScore,
                soloBestStreak = newSoloBestStreak,
                isNewSoloRecord = newSoloRecord,
                coopBestScore = newCoopBestScore,
                coopBestStreak = newCoopBestStreak,
                isNewCoopRecord = newCoopRecord,
                streakCount = nextStreak,
                bestStreak = nextBest,
                lastRoundWon = true,
                timedOut = false,
                winnerTeam = winner,
                roundHistory = updatedHistory
            )
        }
    }

    // --- Comedy Replay & Dedicated Pass-to-Next-Player/Team ---

    fun buildShareSlurIntent(): Intent? {
        haptics.tap()
        val file = _uiState.value.recordedAudio?.rawFile ?: return null
        if (!file.exists()) return null
        val app = getApplication<Application>()
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Listen to my backwards attempt in SLUR! 😂")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun finishCoopEarlyToSummary() {
        stopAllAudioAndTimers()
        soundEffects.playSuccessFanfare()
        haptics.winCelebration()
        _uiState.update {
            val isSolo = it.mode == GameMode.SOLO
            it.copy(
                winnerTeam = Team(
                    0,
                    if (isSolo) "Solo Run" else "Group Co-op",
                    if (isSolo) Color(0xFFFFD166) else Color(0xFF00F5D4),
                    it.coopScore
                ),
                screen = GameScreen.VICTORY
            )
        }
    }

    fun nextTurn() {
        stopAllAudioAndTimers()
        val state = _uiState.value

        if (state.mode == GameMode.FREE_PLAY) {
            openFreePlaySetup()
            return
        }

        val soloDone = state.mode == GameMode.SOLO &&
            state.soloTotalRounds != null &&
            state.roundNumber >= state.soloTotalRounds

        val coopDone = state.mode == GameMode.COOP &&
            state.coopTotalRounds != null &&
            state.roundNumber >= state.coopTotalRounds

        if (soloDone || coopDone || state.winnerTeam != null) {
            soundEffects.playSuccessFanfare()
            haptics.winCelebration()
            _uiState.update { it.copy(screen = GameScreen.VICTORY) }
            return
        }

        clearTurnAudioState()

        if (state.mode == GameMode.SOLO) {
            // Solo skips the Pass Device screen and jumps straight into the next round!
            haptics.pageTransition()
            _uiState.update {
                it.copy(
                    roundNumber = it.roundNumber + 1,
                    selectedCategory = null,
                    rolledWordCount = null,
                    secretPhrase = "",
                    screen = GameScreen.TOPIC_WHEEL
                )
            }
            return
        }

        soundEffects.playTapeEject()
        haptics.pageTransition()

        if (state.mode == GameMode.COOP) {
            val nextRound = state.roundNumber + 1
            val roundInfo = if (state.coopTotalRounds != null) {
                "Round $nextRound of ${state.coopTotalRounds}"
            } else {
                "Round $nextRound • Score ${state.coopScore}"
            }
            _uiState.update {
                it.copy(
                    roundNumber = nextRound,
                    selectedCategory = null,
                    rolledWordCount = null,
                    secretPhrase = "",
                    passReason = PassReason.NEXT_PLAYER_COOP,
                    passSubtitle = roundInfo,
                    screen = GameScreen.PASS_DEVICE
                )
            }
        } else {
            val nextIdx = (state.currentTeamIndex + 1) % state.teams.size
            val nextRound = if (nextIdx == 0) state.roundNumber + 1 else state.roundNumber
            _uiState.update {
                it.copy(
                    currentTeamIndex = nextIdx,
                    bombGuesserTeamIndex = (nextIdx + 1) % state.teams.size,
                    bombAttemptsUsed = 0,
                    bombPointsEarnedThisRound = 0,
                    bombDefuserName = "",
                    bombWasDefused = false,
                    roundNumber = nextRound,
                    selectedCategory = null,
                    rolledWordCount = null,
                    secretPhrase = "",
                    hasKnownPhraseText = state.phraseSource == PhraseSource.MIXTAPE,
                    passReason = PassReason.NEXT_TURN_BATTLE,
                    passSubtitle = when {
                        state.isPassTheBomb && state.phraseSource == PhraseSource.FREESTYLE ->
                            "Your turn to record the next bomb!"
                        state.isPassTheBomb ->
                            "Your turn to spin & arm the next bomb!"
                        state.phraseSource == PhraseSource.FREESTYLE ->
                            "Your turn to record a freestyle phrase!"
                        else ->
                            "Your turn — spin & take the mic!"
                    },
                    screen = GameScreen.PASS_DEVICE
                )
            }
        }
    }

    fun proceedFromPassDevice() {
        stopAllAudioAndTimers()
        soundEffects.playTapeClick()
        haptics.pageTransition()
        val state = _uiState.value
        val nextScreen = when {
            state.passReason == PassReason.PASS_BOMB_TO_OPPONENT -> GameScreen.PROMPT_AND_RECORD
            state.passReason == PassReason.NEXT_TURN_BATTLE && state.phraseSource == PhraseSource.FREESTYLE ->
                GameScreen.PASS_BOMB_COMPOSE
            else -> GameScreen.TOPIC_WHEEL
        }
        _uiState.update {
            it.copy(
                recordedAudio = if (state.passReason == PassReason.PASS_BOMB_TO_OPPONENT) null else it.recordedAudio,
                timerSecondsLeft = 30,
                timerRunning = false,
                timerStartedAtMs = 0L,
                lastGuessFeedback = null,
                playbackSpeed = 1.0f,
                screen = nextScreen
            )
        }
    }

    // =========================================================================
    // BACKWARDS KARAOKE — CHOIR STUDIO (20s MAX RECORDING + MULTI-TRACK MIXER)
    // =========================================================================

    private var maxRecCapJob: Job? = null

    fun openKaraokeSource() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                mode = GameMode.KARAOKE,
                karaokeTracks = emptyList(),
                karaokeMixedFile = null,
                karaokePlayBackwards = false,
                screen = GameScreen.KARAOKE_SOURCE
            )
        }
    }

    fun selectKaraokeSource(isMixtape: Boolean) {
        haptics.pageTransition()
        clearDirFiles(karaokeDir)
        if (isMixtape) {
            _uiState.update {
                it.copy(
                    karaokeIsMixtape = true,
                    karaokeGenre = null,
                    karaokeSong = null,
                    karaokeTracks = emptyList(),
                    karaokeMixedFile = null,
                    screen = GameScreen.KARAOKE_GENRE
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    karaokeIsMixtape = false,
                    karaokeGenre = null,
                    karaokeSong = null,
                    karaokeTracks = emptyList(),
                    karaokeMixedFile = null,
                    recordError = null,
                    screen = GameScreen.KARAOKE_LEAD
                )
            }
        }
    }

    fun selectKaraokeGenre(genre: KaraokeGenre) {
        haptics.pageTransition()
        val song = genre.songs.random()
        _uiState.update {
            it.copy(
                karaokeGenre = genre,
                karaokeSong = song,
                recordError = null,
                screen = GameScreen.KARAOKE_LEAD
            )
        }
    }

    fun shuffleKaraokeSong() {
        haptics.tap()
        val genre = _uiState.value.karaokeGenre ?: return
        val current = _uiState.value.karaokeSong
        val pool = genre.songs.filterNot { it.title == current?.title }.ifEmpty { genre.songs }
        _uiState.update { it.copy(karaokeSong = pool.random()) }
    }

    fun startKaraokeRecord(isLead: Boolean) {
        if (_uiState.value.isProcessingRecording || _uiState.value.isRecording) return
        audioPlayer.stop()
        _uiState.update { it.copy(recordError = null) }
        haptics.recordStart()
        if (!voiceRecorder.startRecording()) {
            _uiState.update { it.copy(recordError = "Couldn't access microphone — check permission.") }
            return
        }
        // Enforce crisp 20-second Karaoke cap!
        maxRecCapJob?.cancel()
        maxRecCapJob = viewModelScope.launch {
            delay(20_000L)
            if (_uiState.value.isRecording) {
                if (isLead) stopKaraokeLeadRecord() else stopKaraokeSingerRecord()
            }
        }
    }

    fun stopKaraokeLeadRecord() {
        maxRecCapJob?.cancel()
        maxRecCapJob = null
        if (!_uiState.value.isRecording) {
            return
        }
        _uiState.update { it.copy(isProcessingRecording = true) }
        viewModelScope.launch {
            val res = voiceRecorder.stopAndProcess(
                outputDir = karaokeDir,
                rawFileName = "lead_forward.wav",
                flippedFileName = "lead_reverse.wav"
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playPop()
                    haptics.pageTransition()
                    val origTrack = KaraokeTrack(
                        id = 0,
                        label = "Original Lead",
                        isOriginal = true,
                        color = Color(0xFFFFD166),
                        forwardFile = rec.rawFile,
                        reverseFile = rec.flippedFile,
                        waveform = rec.rawWaveform,
                        selectedForChoir = false
                    )
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            promptForwardFile = rec.rawFile,
                            promptReverseFile = rec.flippedFile,
                            promptForwardWave = rec.rawWaveform,
                            promptReverseWave = rec.flippedWaveform,
                            karaokeTracks = listOf(origTrack),
                            karaokeMixedFile = null,
                            playbackSpeed = 1.0f,
                            screen = GameScreen.KARAOKE_PASS
                        )
                    }
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            recordError = err.message ?: "Hold while singing!"
                        )
                    }
                }
            )
        }
    }

    fun proceedToKaraokeSinger() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                recordError = null,
                playbackSpeed = 1.0f,
                hasListenedReverseThisRound = false,
                screen = GameScreen.KARAOKE_SINGER
            )
        }
    }

    fun stopKaraokeSingerRecord(customName: String = "") {
        maxRecCapJob?.cancel()
        maxRecCapJob = null
        if (!_uiState.value.isRecording) {
            return
        }
        _uiState.update { it.copy(isProcessingRecording = true) }
        viewModelScope.launch {
            val singerNum = _uiState.value.karaokeTracks.size // 1..N (since track 0 is Original Lead)
            val res = voiceRecorder.stopAndProcess(
                outputDir = karaokeDir,
                rawFileName = "singer_${singerNum}_slur.wav",
                flippedFileName = "singer_${singerNum}_flipped.wav"
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playPop()
                    haptics.pageTransition()
                    val cleanName = customName.trim().ifEmpty { "Singer $singerNum" }
                    val trackColor = TEAM_PALETTE[(singerNum - 1) % TEAM_PALETTE.size]
                    val newTrack = KaraokeTrack(
                        id = singerNum,
                        label = cleanName,
                        isOriginal = false,
                        color = trackColor,
                        forwardFile = rec.flippedFile, // Flipped forwards = their singing!
                        reverseFile = rec.rawFile,     // Raw backwards = demon chant!
                        waveform = rec.flippedWaveform,
                        selectedForChoir = true
                    )
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            karaokeTracks = it.karaokeTracks + newTrack,
                            karaokeMixedFile = null,
                            screen = GameScreen.KARAOKE_PASS
                        )
                    }
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            recordError = err.message ?: "Hold while singing!"
                        )
                    }
                }
            )
        }
    }

    fun finishKaraokeToMixer() {
        stopAllAudioAndTimers()
        soundEffects.playSuccessFanfare()
        haptics.winCelebration()
        _uiState.update {
            it.copy(
                karaokePlayBackwards = false,
                karaokeMixedFile = null,
                screen = GameScreen.KARAOKE_MIXER
            )
        }
    }

    fun toggleKaraokeTrackSelection(trackId: Int) {
        haptics.tap()
        audioPlayer.stop()
        _uiState.update { state ->
            state.copy(
                karaokeTracks = state.karaokeTracks.map { t ->
                    if (t.id == trackId) t.copy(selectedForChoir = !t.selectedForChoir) else t
                },
                karaokeMixedFile = null
            )
        }
    }

    fun setKaraokeMixerBackwards(backwards: Boolean) {
        haptics.tap()
        audioPlayer.stop()
        _uiState.update { it.copy(karaokePlayBackwards = backwards, karaokeMixedFile = null) }
    }

    fun playKaraokeTrackSolo(track: KaraokeTrack) {
        haptics.tap()
        val file = if (_uiState.value.karaokePlayBackwards) track.reverseFile else track.forwardFile
        audioPlayer.play(file, "karaoke_solo_${track.id}", speed = 1.0f)
    }

    fun playKaraokeChoir() {
        haptics.tap()
        val state = _uiState.value
        val selected = state.karaokeTracks.filter { it.selectedForChoir }
        if (selected.isEmpty()) return
        val files = selected.map { if (state.karaokePlayBackwards) it.reverseFile else it.forwardFile }
        viewModelScope.launch {
            _uiState.update { it.copy(karaokeIsMixing = true) }
            val outFile = File(karaokeDir, "choir_mix_${System.currentTimeMillis()}.wav")
            val mixed = withContext(Dispatchers.IO) {
                WavProcessor.mixWavFiles(files, outFile)
            }
            _uiState.update { it.copy(karaokeIsMixing = false, karaokeMixedFile = mixed) }
            mixed?.let { audioPlayer.play(it, "karaoke_choir", speed = 1.0f) }
        }
    }

    fun buildShareKaraokeChoirIntent(): Intent? {
        haptics.tap()
        val state = _uiState.value
        val file = state.karaokeMixedFile ?: run {
            val selected = state.karaokeTracks.filter { it.selectedForChoir }
            if (selected.isEmpty()) return null
            val files = selected.map { if (state.karaokePlayBackwards) it.reverseFile else it.forwardFile }
            WavProcessor.mixWavFiles(files, File(karaokeDir, "slur_choir_share.wav"))
        } ?: return null
        if (!file.exists()) return null
        val app = getApplication<Application>()
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Listen to our cursed SLUR Backwards Choir! 🎤😂")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    // =========================================================================
    // TAPE ROT — BACKWARDS TELEPHONE (ENDLESS CHAIN + EVOLUTION TIMELINE)
    // =========================================================================

    fun openTapeRotSource() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                mode = GameMode.TAPE_ROT,
                tapeRotSteps = emptyList(),
                tapeRotOriginPhrase = "",
                tapeRotPromptFile = null,
                screen = GameScreen.TAPE_ROT_SOURCE
            )
        }
    }

    fun selectTapeRotSource(isMixtape: Boolean) {
        haptics.pageTransition()
        clearDirFiles(tapeRotDir)
        val phrase = if (isMixtape) {
            val cat = WordBank.categories.random()
            val wc = listOf(2, 3, 4).random()
            WordBank.pickPhrase(cat, wc, emptySet())
        } else ""
        _uiState.update {
            it.copy(
                tapeRotIsMixtape = isMixtape,
                tapeRotOriginPhrase = phrase,
                tapeRotSteps = emptyList(),
                tapeRotPromptFile = null,
                recordError = null,
                screen = GameScreen.TAPE_ROT_ORIGIN
            )
        }
    }

    fun shuffleTapeRotPhrase() {
        haptics.tap()
        val cat = WordBank.categories.random()
        val wc = listOf(2, 3, 4).random()
        val phrase = WordBank.pickPhrase(cat, wc, setOf(_uiState.value.tapeRotOriginPhrase.lowercase()))
        _uiState.update { it.copy(tapeRotOriginPhrase = phrase) }
    }

    fun startTapeRotOriginRecord() {
        startHoldRecordBackwards()
    }

    fun stopTapeRotOriginRecord() {
        if (!_uiState.value.isRecording) {
            return
        }
        _uiState.update { it.copy(isProcessingRecording = true) }
        viewModelScope.launch {
            val res = voiceRecorder.stopAndProcess(
                outputDir = tapeRotDir,
                rawFileName = "step_0_forward.wav",
                flippedFileName = "step_0_reverse.wav"
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playPop()
                    haptics.pageTransition()
                    val originStep = TapeRotStep(
                        stepNumber = 1,
                        label = "Player 1 (Origin)",
                        color = Color(0xFFFFD166),
                        forwardFile = rec.rawFile,
                        reverseFile = rec.flippedFile,
                        waveform = rec.rawWaveform
                    )
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            tapeRotSteps = listOf(originStep),
                            tapeRotPromptFile = rec.flippedFile, // Reverse clip for Player 2!
                            tapeRotPromptWave = rec.flippedWaveform,
                            playbackSpeed = 1.0f,
                            screen = GameScreen.TAPE_ROT_PASS
                        )
                    }
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(isProcessingRecording = false, recordError = err.message ?: "Hold while speaking!")
                    }
                }
            )
        }
    }

    fun proceedToTapeRotMimic() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                recordError = null,
                playbackSpeed = 1.0f,
                hasListenedTapeRotPrompt = false,
                screen = GameScreen.TAPE_ROT_MIMIC
            )
        }
    }

    fun playTapeRotPrompt() {
        haptics.tap()
        _uiState.update { it.copy(hasListenedTapeRotPrompt = true) }
        val state = _uiState.value
        state.tapeRotPromptFile?.let { file ->
            audioPlayer.play(file, "taperot_prompt", speed = state.playbackSpeed)
        }
    }

    fun stopTapeRotMimicRecord() {
        if (!_uiState.value.isRecording) {
            return
        }
        _uiState.update { it.copy(isProcessingRecording = true) }
        viewModelScope.launch {
            val stepNum = _uiState.value.tapeRotSteps.size + 1
            val res = voiceRecorder.stopAndProcess(
                outputDir = tapeRotDir,
                rawFileName = "step_${stepNum}_slur.wav",
                flippedFileName = "step_${stepNum}_flipped.wav"
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playPop()
                    haptics.pageTransition()
                    val step = TapeRotStep(
                        stepNumber = stepNum,
                        label = "Player $stepNum",
                        color = TEAM_PALETTE[(stepNum - 2).coerceAtLeast(0) % TEAM_PALETTE.size],
                        forwardFile = rec.flippedFile, // Flipped forwards = degraded phrase!
                        reverseFile = rec.rawFile,     // Raw backwards = prompt for NEXT player!
                        waveform = rec.flippedWaveform
                    )
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            tapeRotSteps = it.tapeRotSteps + step,
                            // Next player hears THIS player's backwards slur so the tape rots with every handoff!
                            tapeRotPromptFile = rec.rawFile,
                            tapeRotPromptWave = rec.rawWaveform,
                            screen = GameScreen.TAPE_ROT_PASS
                        )
                    }
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(isProcessingRecording = false, recordError = err.message ?: "Hold while speaking!")
                    }
                }
            )
        }
    }

    fun finishTapeRotToReveal() {
        stopAllAudioAndTimers()
        soundEffects.playSuccessFanfare()
        haptics.winCelebration()
        _uiState.update { it.copy(screen = GameScreen.TAPE_ROT_REVEAL) }
    }

    fun playTapeRotStep(step: TapeRotStep, backwards: Boolean) {
        haptics.tap()
        val file = if (backwards) step.reverseFile else step.forwardFile
        audioPlayer.play(file, "taperot_step_${step.stepNumber}_${if (backwards) "rev" else "fwd"}", speed = 1.0f)
    }

    fun playTapeRotFullEvolution() {
        haptics.tap()
        val steps = _uiState.value.tapeRotSteps
        if (steps.isEmpty()) return
        viewModelScope.launch {
            val outFile = File(tapeRotDir, "evolution_${System.currentTimeMillis()}.wav")
            val merged = withContext(Dispatchers.IO) {
                WavProcessor.concatWavFiles(steps.map { it.forwardFile }, outFile)
            }
            merged?.let { audioPlayer.play(it, "taperot_evolution", speed = 1.0f) }
        }
    }

    // =========================================================================
    // 60-SECOND BLITZ — RAPID-FIRE SPEED SPRINT (1-2 WORD MIXTAPE PHRASES)
    // =========================================================================

    fun openBlitzSetup() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(mode = GameMode.BLITZ, screen = GameScreen.BLITZ_SETUP)
        }
    }

    fun setBlitzDuration(seconds: Int) {
        haptics.tap()
        _uiState.update { it.copy(blitzDurationSec = seconds) }
    }

    fun startBlitzMatch() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        clearHistoryFiles()
        haptics.pageTransition()
        val dur = _uiState.value.blitzDurationSec
        _uiState.update {
            it.copy(
                mode = GameMode.BLITZ,
                blitzSecondsLeft = dur,
                blitzScore = 0,
                blitzSkipped = 0,
                isNewBlitzRecord = false,
                blitzHasRecordedCurrent = false,
                usedPhrases = emptySet(),
                roundHistory = emptyList(),
                lastGuessFeedback = null,
                screen = GameScreen.BLITZ_PLAY
            )
        }
        loadNextBlitzPhrase()
        startBlitzCountdown()
    }

    private fun startBlitzCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = _uiState.value.blitzSecondsLeft
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining -= 1
                _uiState.update { it.copy(blitzSecondsLeft = remaining) }
                if (remaining in 1..5) {
                    soundEffects.playCountdownTick(urgent = remaining <= 2)
                    haptics.countdownPulse(urgent = remaining <= 2)
                }
            }
            if (isActive && _uiState.value.screen == GameScreen.BLITZ_PLAY) {
                finishBlitzRun()
            }
        }
    }

    private fun loadNextBlitzPhrase() {
        val state = _uiState.value
        val (cat, phrase) = WordBank.pickQuickBlitzPhrase(state.usedPhrases)
        _uiState.update {
            it.copy(
                selectedCategory = cat,
                secretPhrase = phrase,
                hasKnownPhraseText = true,
                usedPhrases = it.usedPhrases + phrase.lowercase(),
                recordedAudio = null,
                promptReverseWave = emptyList(),
                blitzHasRecordedCurrent = false,
                hasListenedReverseThisRound = false,
                lastGuessFeedback = null,
                recordError = null,
                isSynthesizing = true
            )
        }
        synthesizePhrase(phrase)
    }

    fun releaseBlitzRecordBackwards() {
        if (!_uiState.value.isRecording) {
            return
        }
        _uiState.update { it.copy(isProcessingRecording = true) }
        viewModelScope.launch {
            val tagNum = _uiState.value.roundHistory.size + 1
            val res = voiceRecorder.stopAndProcess(
                outputDir = historyDir,
                rawFileName = "blitz_${tagNum}_slur.wav",
                flippedFileName = "blitz_${tagNum}_flipped.wav"
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playPop()
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            recordedAudio = rec,
                            blitzHasRecordedCurrent = true,
                            recordError = null
                        )
                    }
                    // Immediately auto-play their flipped clip to keep the Blitz pace electric!
                    audioPlayer.play(rec.flippedFile, "team_flipped", speed = 1.0f)
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(isProcessingRecording = false, recordError = err.message ?: "Hold while speaking!")
                    }
                }
            )
        }
    }

    fun submitBlitzGuess(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val state = _uiState.value
        val match = PhraseMatcher.matchGuess(state.secretPhrase, listOf(clean))
        if (match.isMatch) {
            audioPlayer.stop()
            soundEffects.playSuccessFanfare()
            haptics.winCelebration()
            val nextScore = state.blitzScore + 1
            var best = state.blitzBestScore
            var isNew = state.isNewBlitzRecord
            if (nextScore > best) {
                best = nextScore
                isNew = true
                prefs.edit().putInt("blitz_best_score", best).apply()
            }
            val rec = RoundRecord(
                roundNumber = state.roundHistory.size + 1,
                teamId = 0,
                ownerName = state.selectedCategory?.name ?: "Blitz",
                ownerColor = state.selectedCategory?.accentColor ?: Color(0xFFFFD166),
                phrase = state.secretPhrase,
                won = true,
                solveTimeSec = null,
                rawFile = state.recordedAudio?.rawFile,
                flippedFile = state.recordedAudio?.flippedFile
            )
            _uiState.update {
                it.copy(
                    blitzScore = nextScore,
                    blitzBestScore = best,
                    isNewBlitzRecord = isNew,
                    roundHistory = it.roundHistory + rec
                )
            }
            loadNextBlitzPhrase()
        } else {
            soundEffects.playFailBuzzer()
            haptics.wrongBuzz()
            _uiState.update {
                it.copy(
                    lastGuessFeedback = "Not \"$clean\"!",
                    wrongGuessShakeTrigger = it.wrongGuessShakeTrigger + 1
                )
            }
        }
    }

    fun skipBlitzPhrase() {
        audioPlayer.stop()
        haptics.tap()
        val state = _uiState.value
        val rec = RoundRecord(
            roundNumber = state.roundHistory.size + 1,
            teamId = 0,
            ownerName = state.selectedCategory?.name ?: "Skipped",
            ownerColor = Color(0xFFFF5D73),
            phrase = state.secretPhrase,
            won = false,
            solveTimeSec = null,
            rawFile = state.recordedAudio?.rawFile,
            flippedFile = state.recordedAudio?.flippedFile
        )
        _uiState.update {
            it.copy(
                blitzSkipped = it.blitzSkipped + 1,
                roundHistory = it.roundHistory + rec
            )
        }
        loadNextBlitzPhrase()
    }

    private fun finishBlitzRun() {
        stopAllAudioAndTimers()
        soundEffects.playSuccessFanfare()
        haptics.winCelebration()
        _uiState.update { it.copy(screen = GameScreen.BLITZ_SUMMARY) }
    }

    fun rematch() {
        haptics.tap()
        when (_uiState.value.mode) {
            GameMode.SOLO -> startSoloMatch()
            GameMode.COOP -> startCoopMatch()
            GameMode.BATTLE_1V1, GameMode.BATTLE_TEAMS -> startBattleMatch()
            GameMode.FREE_PLAY -> openFreePlaySetup()
            GameMode.KARAOKE -> openKaraokeSource()
            GameMode.TAPE_ROT -> openTapeRotSource()
            GameMode.BLITZ -> startBlitzMatch()
        }
    }

    fun stopDemoExample() {
        demoJob?.cancel()
        demoJob = null
        audioPlayer.stop()
        _uiState.update { it.copy(demoStep = 0) }
    }

    fun playDemoExample() {
        if (_uiState.value.demoStep != 0) {
            stopDemoExample()
            return
        }
        haptics.tap()
        demoJob?.cancel()
        demoJob = viewModelScope.launch {
            _uiState.update { it.copy(demoStep = 1) }
            val demoDir = File(audioDir, "demo")
            val res = ttsManager.synthesizePhrase("Aston Villa", demoDir)
            val synth = res.getOrNull()
            if (synth == null) {
                _uiState.update { it.copy(demoStep = 0) }
                return@launch
            }
            val step1Done = kotlinx.coroutines.CompletableDeferred<Unit>()
            audioPlayer.play(synth.forwardFile, "demo_fwd", speed = 1.0f) {
                step1Done.complete(Unit)
            }
            step1Done.await()
            delay(450L)
            _uiState.update { it.copy(demoStep = 2) }
            val step2Done = kotlinx.coroutines.CompletableDeferred<Unit>()
            audioPlayer.play(synth.reverseFile, "demo_rev", speed = 1.0f) {
                step2Done.complete(Unit)
            }
            step2Done.await()
            _uiState.update { it.copy(demoStep = 0) }
        }
    }

    // --- 3-Card Interactive Walkthrough + Live Mic Try-It ---

    fun openWalkthrough() {
        stopAllAudioAndTimers()
        soundEffects.playTapeClick()
        _uiState.update {
            it.copy(
                screen = GameScreen.WALKTHROUGH,
                walkthroughStep = 0,
                walkthroughTryAudio = null,
                hasListenedWalkthroughReverse = false,
                recordError = null,
                isProcessingRecording = false
            )
        }
        ensureWalkthroughSampleReady()
    }

    private fun ensureWalkthroughSampleReady() {
        if (walkthroughSampleSynth != null) {
            val s = walkthroughSampleSynth!!
            _uiState.update {
                it.copy(
                    walkthroughSampleWaveFwd = s.forwardWaveform,
                    walkthroughSampleWaveRev = s.reverseWaveform,
                    walkthroughSampleLoading = false
                )
            }
            return
        }
        _uiState.update { it.copy(walkthroughSampleLoading = true) }
        viewModelScope.launch {
            val demoDir = File(audioDir, "demo")
            val synth = ttsManager.synthesizePhrase("Aston Villa", demoDir).getOrNull()
            walkthroughSampleSynth = synth
            _uiState.update {
                it.copy(
                    walkthroughSampleWaveFwd = synth?.forwardWaveform ?: emptyList(),
                    walkthroughSampleWaveRev = synth?.reverseWaveform ?: emptyList(),
                    walkthroughSampleLoading = false
                )
            }
        }
    }

    fun setWalkthroughStep(step: Int) {
        audioPlayer.stop()
        if (voiceRecorder.isRecording.value) voiceRecorder.cancelRecording()
        soundEffects.playTapeClick()
        haptics.tap()
        _uiState.update {
            it.copy(
                walkthroughStep = step.coerceIn(0, 2),
                recordError = null
            )
        }
    }

    fun completeWalkthrough() {
        prefs.edit().putBoolean("has_seen_walkthrough", true).apply()
        stopAllAudioAndTimers()
        soundEffects.playTapeEject()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                hasSeenWalkthrough = true,
                walkthroughTryAudio = null,
                recordError = null,
                screen = GameScreen.HOME
            )
        }
    }

    fun playWalkthroughSample(backwards: Boolean) {
        soundEffects.playTapeClick()
        haptics.tap()
        if (backwards) {
            _uiState.update { it.copy(hasListenedWalkthroughReverse = true) }
        }
        viewModelScope.launch {
            if (walkthroughSampleSynth == null) {
                val demoDir = File(audioDir, "demo")
                walkthroughSampleSynth = ttsManager.synthesizePhrase("Aston Villa", demoDir).getOrNull()
                _uiState.update {
                    it.copy(
                        walkthroughSampleWaveFwd = walkthroughSampleSynth?.forwardWaveform ?: emptyList(),
                        walkthroughSampleWaveRev = walkthroughSampleSynth?.reverseWaveform ?: emptyList(),
                        walkthroughSampleLoading = false
                    )
                }
            }
            val synth = walkthroughSampleSynth ?: return@launch
            if (backwards) {
                audioPlayer.play(synth.reverseFile, "wt_rev", speed = 1.0f)
            } else {
                audioPlayer.play(synth.forwardFile, "wt_fwd", speed = 1.0f)
            }
        }
    }

    fun startWalkthroughTryRecord() {
        if (_uiState.value.isProcessingRecording || _uiState.value.isRecording) return
        audioPlayer.stop()
        _uiState.update { it.copy(recordError = null) }
        haptics.recordStart()
        if (!voiceRecorder.startRecording()) {
            _uiState.update { it.copy(recordError = "Microphone could not start. Check audio permission.") }
        }
    }

    fun completeWalkthroughTryRecord() {
        if (!_uiState.value.isRecording) return
        _uiState.update { it.copy(isProcessingRecording = true) }
        viewModelScope.launch {
            val demoDir = File(audioDir, "demo")
            val res = voiceRecorder.stopAndProcess(
                outputDir = demoDir,
                rawFileName = "wt_try_raw.wav",
                flippedFileName = "wt_try_flipped.wav"
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playTapeWhirr()
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            walkthroughTryAudio = rec,
                            recordError = null
                        )
                    }
                    // Immediately auto-play their voice flipped forwards so the room gets the instant laugh!
                    audioPlayer.play(rec.flippedFile, "wt_try_flipped", speed = 1.0f)
                },
                onFailure = { err ->
                    haptics.wrongBuzz()
                    _uiState.update {
                        it.copy(
                            isProcessingRecording = false,
                            recordError = err.message ?: "Tap to start, speak, then tap Stop!"
                        )
                    }
                }
            )
        }
    }

    fun playWalkthroughTryAudio(flipped: Boolean) {
        val rec = _uiState.value.walkthroughTryAudio ?: return
        if (flipped) soundEffects.playTapeWhirr() else soundEffects.playTapeClick()
        haptics.tap()
        if (flipped) {
            audioPlayer.play(rec.flippedFile, "wt_try_flipped", speed = 1.0f)
        } else {
            audioPlayer.play(rec.rawFile, "wt_try_raw", speed = 1.0f)
        }
    }

    fun resetWalkthroughTryAudio() {
        audioPlayer.stop()
        soundEffects.playTapeClick()
        _uiState.update { it.copy(walkthroughTryAudio = null, recordError = null) }
    }

    fun stopAllAudioAndTimers() {
        timerJob?.cancel()
        timerJob = null
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
        demoJob?.cancel()
        demoJob = null
        maxRecCapJob?.cancel()
        maxRecCapJob = null
        haptics.cancelAll()
        audioPlayer.stop()
        if (voiceRecorder.isRecording.value) {
            voiceRecorder.cancelRecording()
        }
        _uiState.update { it.copy(timerRunning = false, demoStep = 0) }
    }

    private fun clearTurnAudioState() {
        _uiState.update {
            it.copy(
                promptForwardFile = null,
                promptReverseFile = null,
                promptForwardWave = emptyList(),
                promptReverseWave = emptyList(),
                recordedAudio = null,
                liveWaveBars = emptyList(),
                recordingElapsedMs = 0L,
                recordError = null,
                synthError = null,
                isSynthesizing = false,
                isProcessingRecording = false,
                activeVoiceLabel = "",
                hasListenedReverseThisRound = false
            )
        }
    }

    private fun clearHistoryFiles() {
        clearDirFiles(historyDir)
    }

    private fun clearDirFiles(dir: File) {
        try {
            dir.listFiles()?.forEach { it.delete() }
        } catch (_: Throwable) {
        }
    }

    override fun onCleared() {
        stopAllAudioAndTimers()
        ttsManager.release()
        super.onCleared()
    }
}
