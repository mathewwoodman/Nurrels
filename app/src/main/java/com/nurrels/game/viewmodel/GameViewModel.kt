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
import com.nurrels.game.data.GameCategory
import com.nurrels.game.data.WordBank
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

import android.content.Context

enum class GameScreen {
    SPLASH,
    HOME,
    COOP_SETUP,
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
    VICTORY
}

enum class GameMode {
    COOP,
    BATTLE_1V1,
    BATTLE_TEAMS,
    FREE_PLAY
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

data class GameUiState(
    val screen: GameScreen = GameScreen.SPLASH,
    val mode: GameMode = GameMode.BATTLE_TEAMS,

    // Co-op setup & persisted bests
    val coopTotalRounds: Int? = 10, // 1..20 or null (Endless)
    val coopScore: Int = 0,
    val coopBestScore: Int = 0,
    val coopBestStreak: Int = 0,
    val isNewCoopRecord: Boolean = false,
    val streakCount: Int = 0,
    val bestStreak: Int = 0,

    // Battle setup (1v1 & Teams, Traditional & Pass the Bomb)
    val battleIsOneOnOne: Boolean = true,
    val battleRule: BattleRule = BattleRule.TRADITIONAL,
    val hideAnswerInTeams: Boolean = false,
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
    val bombWasDefused: Boolean = false,
    val passReason: PassReason = PassReason.NEXT_PLAYER_COOP,
    val passSubtitle: String = "",

    // Current turn data
    val selectedCategory: GameCategory? = null,
    val rolledWordCount: Int? = null, // 1..4 words
    val secretPhrase: String = "",
    val hasKnownPhraseText: Boolean = true,
    val activeVoiceLabel: String = "",

    // Compose / Free Play input toggle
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
    val roundHistory: List<RoundRecord> = emptyList()
) {
    val currentTeam: Team
        get() = teams.getOrElse(currentTeamIndex) { teams.first() }

    val bombGuesserTeam: Team
        get() = teams.getOrElse(bombGuesserTeamIndex) { teams.last() }

    val isPassTheBomb: Boolean
        get() = (mode == GameMode.BATTLE_1V1 || mode == GameMode.BATTLE_TEAMS) &&
            battleRule == BattleRule.PASS_THE_BOMB

    /**
     * When true, the speaker does NOT see the secret phrase on Prompt & Record —
     * they only hear the AI reverse clip and copy it backwards (Co-op, 1v1 Traditional, or Teams + Hide Answer).
     */
    val shouldHideAnswerOnPrompt: Boolean
        get() = when (mode) {
            GameMode.COOP -> true
            GameMode.BATTLE_1V1 -> battleRule == BattleRule.TRADITIONAL
            GameMode.BATTLE_TEAMS -> battleRule == BattleRule.TRADITIONAL && hideAnswerInTeams
            GameMode.FREE_PLAY -> false
        }

    val currentSpeakerName: String
        get() = when (mode) {
            GameMode.COOP -> "Player"
            GameMode.BATTLE_1V1, GameMode.BATTLE_TEAMS -> currentTeam.name
            GameMode.FREE_PLAY -> "Speaker"
        }

    val currentGuesserName: String
        get() = when {
            mode == GameMode.COOP -> "Everyone"
            isPassTheBomb -> bombGuesserTeam.name
            else -> currentTeam.name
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
    private val ttsManager = TtsManager(application)
    private val voiceRecorder = VoiceRecorder()
    private val audioPlayer = AudioPlayer()
    val soundEffects = SoundEffects()
    val haptics = HapticEngine(application)

    private val _uiState = MutableStateFlow(
        GameUiState(
            coopBestScore = prefs.getInt("coop_best_score", 0),
            coopBestStreak = prefs.getInt("coop_best_streak", 0)
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var autoAdvanceJob: Job? = null
    private var recordStartJob: Job? = null

    init {
        viewModelScope.launch {
            delay(1350)
            if (_uiState.value.screen == GameScreen.SPLASH) {
                haptics.pageTransition()
                _uiState.update { it.copy(screen = GameScreen.HOME) }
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
                coopTotalRounds = it.coopTotalRounds,
                coopBestScore = it.coopBestScore,
                coopBestStreak = it.coopBestStreak,
                battleIsOneOnOne = it.battleIsOneOnOne,
                battleRule = it.battleRule,
                hideAnswerInTeams = it.hideAnswerInTeams,
                teams = it.teams.map { t -> t.copy(score = 0) },
                targetScore = it.targetScore,
                playerOneName = it.playerOneName,
                playerTwoName = it.playerTwoName
            )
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

    fun openBattleSetup() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                screen = GameScreen.BATTLE_SETUP,
                teams = it.teams.map { t -> t.copy(score = 0) },
                winnerTeam = null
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

    // --- Co-op Setup ---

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

    // --- Battle Setup ---

    fun setBattleFormat(oneOnOne: Boolean) {
        haptics.tap()
        _uiState.update { it.copy(battleIsOneOnOne = oneOnOne) }
    }

    fun setBattleRule(rule: BattleRule) {
        haptics.tap()
        _uiState.update { it.copy(battleRule = rule) }
    }

    fun setHideAnswerInTeams(hide: Boolean) {
        haptics.tap()
        _uiState.update { it.copy(hideAnswerInTeams = hide) }
    }

    fun updatePlayerOneName(name: String) {
        _uiState.update { it.copy(playerOneName = name) }
    }

    fun updatePlayerTwoName(name: String) {
        _uiState.update { it.copy(playerTwoName = name) }
    }

    fun updateTeamName(teamId: Int, name: String) {
        _uiState.update { state ->
            state.copy(
                teams = state.teams.map { if (it.id == teamId) it.copy(name = name) else it }
            )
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
            state.copy(teams = state.teams + Team(nextId, nextName, nextColor))
        }
    }

    fun removeTeam(teamId: Int) {
        haptics.tap()
        _uiState.update { state ->
            if (state.teams.size <= 2) return@update state
            state.copy(teams = state.teams.filterNot { it.id == teamId })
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
            val chosenTeams = if (state.battleIsOneOnOne) {
                val p1 = state.playerOneName.trim().ifEmpty { "Player 1" }
                val p2 = state.playerTwoName.trim().ifEmpty { "Player 2" }
                listOf(
                    Team(0, p1, Color(0xFF00F5D4), 0),
                    Team(1, p2, Color(0xFFFF3CAC), 0)
                )
            } else {
                state.teams.mapIndexed { idx, team ->
                    team.copy(
                        name = team.name.trim().ifEmpty { "Team ${idx + 1}" },
                        score = 0
                    )
                }
            }
            val chosenMode = if (state.battleIsOneOnOne) GameMode.BATTLE_1V1 else GameMode.BATTLE_TEAMS
            val firstScreen = if (state.battleRule == BattleRule.PASS_THE_BOMB) {
                GameScreen.PASS_BOMB_COMPOSE
            } else {
                GameScreen.TOPIC_WHEEL
            }
            state.copy(
                mode = chosenMode,
                teams = chosenTeams,
                streakCount = 0,
                bestStreak = 0,
                currentTeamIndex = 0,
                bombGuesserTeamIndex = 1 % chosenTeams.size,
                bombAttemptsUsed = 0,
                bombWasDefused = false,
                roundNumber = 1,
                usedPhrases = emptySet(),
                winnerTeam = null,
                selectedCategory = null,
                rolledWordCount = null,
                secretPhrase = "",
                hasKnownPhraseText = false,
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
        if (_uiState.value.isProcessingRecording || _uiState.value.isRecording || recordStartJob?.isActive == true) return
        stopAllAudioAndTimers()
        _uiState.update { it.copy(recordError = null) }
        // Fire ONE strong crisp pulse BEFORE opening the mic, then let motor settle 75ms so ZERO buzz enters audio!
        haptics.recordStart()
        recordStartJob = viewModelScope.launch {
            delay(75L)
            if (!voiceRecorder.startRecording()) {
                _uiState.update { it.copy(recordError = "Couldn't access microphone — check permission.") }
            }
        }
    }

    fun stopFfaVoiceRecording(optionalLabel: String) {
        val wasWaitingToStart = recordStartJob?.isActive == true
        recordStartJob?.cancel()
        recordStartJob = null
        if (!_uiState.value.isRecording) {
            if (wasWaitingToStart) {
                haptics.wrongBuzz()
                _uiState.update { it.copy(recordError = "Hold while speaking!") }
            }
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
                    val label = optionalLabel.trim()
                    soundEffects.playPop()
                    haptics.pageTransition()
                    _uiState.update { state ->
                        state.copy(
                            isProcessingRecording = false,
                            secretPhrase = label,
                            hasKnownPhraseText = label.isNotEmpty(),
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
        if (_uiState.value.isProcessingRecording || _uiState.value.isRecording || recordStartJob?.isActive == true) return
        audioPlayer.stop()
        _uiState.update { it.copy(recordError = null) }
        // Fire ONE strong crisp pulse BEFORE opening the mic, then let motor settle 75ms so ZERO buzz enters audio!
        haptics.recordStart()
        recordStartJob = viewModelScope.launch {
            delay(75L)
            if (!voiceRecorder.startRecording()) {
                _uiState.update { it.copy(recordError = "Microphone could not start. Check audio permission.") }
            }
        }
    }

    fun releaseHoldRecordBackwards() {
        val wasWaitingToStart = recordStartJob?.isActive == true
        recordStartJob?.cancel()
        recordStartJob = null
        if (!_uiState.value.isRecording) {
            if (wasWaitingToStart) {
                haptics.wrongBuzz()
                _uiState.update { it.copy(recordError = "Hold while speaking!") }
            }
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
                    soundEffects.playPop()
                    haptics.pageTransition()
                    _uiState.update { state ->
                        if (state.isPassTheBomb) {
                            val firstGuesserIdx = (state.currentTeamIndex + 1) % state.teams.size
                            val guesserTeam = state.teams[firstGuesserIdx]
                            state.copy(
                                isProcessingRecording = false,
                                recordedAudio = rec,
                                recordError = null,
                                bombGuesserTeamIndex = firstGuesserIdx,
                                bombAttemptsUsed = 0,
                                bombWasDefused = false,
                                passReason = PassReason.PASS_BOMB_TO_OPPONENT,
                                passSubtitle = "${state.currentTeam.name} set the bomb — defuse it in 30s!",
                                timerSecondsLeft = 30,
                                timerRunning = false,
                                timerStartedAtMs = 0L,
                                solveTimeSec = null,
                                lastGuessFeedback = null,
                                lastRoundWon = false,
                                timedOut = false,
                                playbackSpeed = 1.0f,
                                screen = GameScreen.PASS_DEVICE
                            )
                        } else {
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
        recordStartJob?.cancel()
        recordStartJob = null
        voiceRecorder.cancelRecording()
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
        haptics.tap()
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun togglePlayPromptReverse() {
        haptics.tap()
        val state = _uiState.value
        state.promptReverseFile?.let { file ->
            audioPlayer.play(file, "prompt_rev", speed = state.playbackSpeed)
        }
    }

    fun togglePlayHowItShouldHaveSounded() {
        haptics.tap()
        val state = _uiState.value
        // Free Play & Pass the Bomb -> REVEAL ANSWER plays the original forward recording;
        // Co-op & Traditional Battle -> HOW IT SHOULD HAVE SOUNDED plays the AI reversed clip!
        val file = if (state.mode == GameMode.FREE_PLAY || state.isPassTheBomb) {
            state.promptForwardFile
        } else {
            state.promptReverseFile
        }
        file?.let { audioPlayer.play(it, "should_sound", speed = 1.0f) }
    }

    fun togglePlayFlippedForTeam() {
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
        haptics.tap()
        val state = _uiState.value
        state.recordedAudio?.rawFile?.let { file ->
            audioPlayer.play(file, "comedy_raw", speed = 1.0f)
        }
    }

    fun playSavedClip(file: File?, tag: String) {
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
                // An opposing team defused the bomb! Bomb setter scores 0 pts.
                resolveRound(ownerWon = false, timedOut = false, bombDefused = true)
            } else {
                val totalOpponents = (state.teams.size - 1).coerceAtLeast(1)
                if (state.bombAttemptsUsed + 1 < totalOpponents) {
                    // Pass bomb to the next opposing team!
                    stopAllAudioAndTimers()
                    soundEffects.playFailBuzzer()
                    haptics.pageTransition()
                    val failedTeamName = state.bombGuesserTeam.name
                    var nextGuesser = (state.bombGuesserTeamIndex + 1) % state.teams.size
                    if (nextGuesser == state.currentTeamIndex) {
                        nextGuesser = (nextGuesser + 1) % state.teams.size
                    }
                    _uiState.update {
                        it.copy(
                            bombGuesserTeamIndex = nextGuesser,
                            bombAttemptsUsed = it.bombAttemptsUsed + 1,
                            timerSecondsLeft = 30,
                            timerRunning = false,
                            timerStartedAtMs = 0L,
                            lastGuessFeedback = null,
                            playbackSpeed = 1.0f,
                            passReason = PassReason.PASS_BOMB_TO_OPPONENT,
                            passSubtitle = "$failedTeamName couldn't crack it — your shot!",
                            screen = GameScreen.PASS_DEVICE
                        )
                    }
                } else {
                    // Nobody defused the bomb — Bomb Setter scores +1!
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
        if (ownerWon) {
            soundEffects.playSuccessFanfare()
            haptics.winCelebration()
        } else {
            soundEffects.playFailBuzzer()
            haptics.wrongBuzz()
        }

        _uiState.update { state ->
            val nextStreak = if (ownerWon) state.streakCount + 1 else 0
            val nextBest = maxOf(state.bestStreak, nextStreak)
            val nextCoopScore = if (ownerWon && state.mode == GameMode.COOP) {
                state.coopScore + 1
            } else {
                state.coopScore
            }

            val updatedTeams = if (ownerWon && (state.mode == GameMode.BATTLE_1V1 || state.mode == GameMode.BATTLE_TEAMS)) {
                state.teams.mapIndexed { idx, team ->
                    if (idx == state.currentTeamIndex) team.copy(score = team.score + 1) else team
                }
            } else {
                state.teams
            }

            val isCoopFinished = state.mode == GameMode.COOP &&
                state.coopTotalRounds != null &&
                state.roundNumber >= state.coopTotalRounds

            val battleWinner = if (
                state.targetScore != null &&
                (state.mode == GameMode.BATTLE_1V1 || state.mode == GameMode.BATTLE_TEAMS)
            ) {
                updatedTeams.firstOrNull { it.score >= state.targetScore }
            } else null

            var newBestScore = state.coopBestScore
            var newBestStreak = state.coopBestStreak
            var newRecord = state.isNewCoopRecord
            if (state.mode == GameMode.COOP) {
                if (nextCoopScore > state.coopBestScore) {
                    newBestScore = nextCoopScore
                    newRecord = true
                    prefs.edit().putInt("coop_best_score", newBestScore).apply()
                }
                if (nextBest > state.coopBestStreak) {
                    newBestStreak = nextBest
                    prefs.edit().putInt("coop_best_streak", newBestStreak).apply()
                }
            }

            val updatedHistory = if (state.mode != GameMode.FREE_PLAY) {
                val ownerTeam = state.currentTeam
                val ownerName = if (state.mode == GameMode.COOP) {
                    "Round ${state.roundNumber}"
                } else {
                    ownerTeam.name
                }
                val ownerColor = if (state.mode == GameMode.COOP) {
                    Color(0xFF00F5D4)
                } else {
                    ownerTeam.color
                }
                state.roundHistory + RoundRecord(
                    roundNumber = state.roundNumber,
                    teamId = if (state.mode == GameMode.COOP) 0 else ownerTeam.id,
                    ownerName = ownerName,
                    ownerColor = ownerColor,
                    phrase = state.secretPhrase.ifBlank { "Custom Recording" },
                    won = ownerWon,
                    solveTimeSec = elapsedSec,
                    rawFile = state.recordedAudio?.rawFile,
                    flippedFile = state.recordedAudio?.flippedFile
                )
            } else {
                state.roundHistory
            }

            val winner = when {
                isCoopFinished -> Team(0, "Group Co-op", Color(0xFF00F5D4), nextCoopScore)
                else -> battleWinner
            }

            state.copy(
                teams = updatedTeams,
                coopScore = nextCoopScore,
                coopBestScore = newBestScore,
                coopBestStreak = newBestStreak,
                isNewCoopRecord = newRecord,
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
            it.copy(
                winnerTeam = Team(0, "Group Co-op", Color(0xFF00F5D4), it.coopScore),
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

        val coopDone = state.mode == GameMode.COOP &&
            state.coopTotalRounds != null &&
            state.roundNumber >= state.coopTotalRounds

        if (coopDone || state.winnerTeam != null) {
            soundEffects.playSuccessFanfare()
            haptics.winCelebration()
            _uiState.update { it.copy(screen = GameScreen.VICTORY) }
            return
        }

        clearTurnAudioState()
        soundEffects.playPop()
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
            val nextTeam = state.teams[nextIdx]
            _uiState.update {
                it.copy(
                    currentTeamIndex = nextIdx,
                    bombGuesserTeamIndex = (nextIdx + 1) % state.teams.size,
                    bombAttemptsUsed = 0,
                    bombWasDefused = false,
                    roundNumber = nextRound,
                    selectedCategory = null,
                    rolledWordCount = null,
                    secretPhrase = "",
                    hasKnownPhraseText = false,
                    passReason = PassReason.NEXT_TURN_BATTLE,
                    passSubtitle = if (state.isPassTheBomb) {
                        "Your turn to set a backwards bomb!"
                    } else {
                        "Your turn — spin & take the mic!"
                    },
                    screen = GameScreen.PASS_DEVICE
                )
            }
        }
    }

    fun proceedFromPassDevice() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        val state = _uiState.value
        val nextScreen = when {
            state.passReason == PassReason.PASS_BOMB_TO_OPPONENT -> GameScreen.TEAM_GUESS
            state.isPassTheBomb -> GameScreen.PASS_BOMB_COMPOSE
            else -> GameScreen.TOPIC_WHEEL
        }
        _uiState.update {
            it.copy(
                timerSecondsLeft = 30,
                timerRunning = false,
                timerStartedAtMs = 0L,
                lastGuessFeedback = null,
                playbackSpeed = 1.0f,
                screen = nextScreen
            )
        }
    }

    fun rematch() {
        haptics.tap()
        when (_uiState.value.mode) {
            GameMode.COOP -> startCoopMatch()
            GameMode.BATTLE_1V1, GameMode.BATTLE_TEAMS -> startBattleMatch()
            GameMode.FREE_PLAY -> openFreePlaySetup()
        }
    }

    fun stopAllAudioAndTimers() {
        timerJob?.cancel()
        timerJob = null
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
        recordStartJob?.cancel()
        recordStartJob = null
        haptics.cancelAll()
        audioPlayer.stop()
        if (voiceRecorder.isRecording.value) {
            voiceRecorder.cancelRecording()
        }
        _uiState.update { it.copy(timerRunning = false) }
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
                activeVoiceLabel = ""
            )
        }
    }

    private fun clearHistoryFiles() {
        try {
            historyDir.listFiles()?.forEach { it.delete() }
        } catch (_: Throwable) {
        }
    }

    override fun onCleared() {
        stopAllAudioAndTimers()
        ttsManager.release()
        super.onCleared()
    }
}
