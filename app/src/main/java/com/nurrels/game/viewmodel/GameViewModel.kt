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

enum class GameScreen {
    SPLASH,
    HOME,
    ONE_ON_ONE_SETUP,
    COMPETITIVE_SETUP,
    FREE_FOR_ALL_SETUP,
    TOPIC_WHEEL,
    DICE_ROLL,
    PROMPT_AND_RECORD,
    TEAM_GUESS,
    RESULT_SPLASH,
    COMEDY_REPLAY,
    VICTORY
}

enum class GameMode {
    ONE_ON_ONE_COOP,
    ONE_ON_ONE_VS,
    COMPETITIVE,
    FREE_FOR_ALL
}

enum class FreeForAllStyle {
    MIMIC_AND_FLIP,
    DIRECT_REVERSE
}

data class Team(
    val id: Int,
    val name: String,
    val color: Color,
    val score: Int = 0
)

data class GameUiState(
    val screen: GameScreen = GameScreen.SPLASH,
    val mode: GameMode = GameMode.COMPETITIVE,

    // 1-on-1 setup preferences
    val oneOnOneCoopSelected: Boolean = true,
    val playerOneName: String = "Player 1",
    val playerTwoName: String = "Player 2",
    val coopScore: Int = 0,
    val streakCount: Int = 0,
    val bestStreak: Int = 0,

    // Teams & match state
    val teams: List<Team> = defaultTeams(),
    val targetScore: Int? = 3, // 3, 5, or null (Endless)
    val currentTeamIndex: Int = 0,
    val roundNumber: Int = 1,
    val usedPhrases: Set<String> = emptySet(),

    // Current turn data
    val selectedCategory: GameCategory? = null,
    val rolledWordCount: Int? = null, // 1..6 words
    val secretPhrase: String = "",
    val hasKnownPhraseText: Boolean = true,
    val activeVoiceLabel: String = "",

    // Free-For-All options
    val ffaStyle: FreeForAllStyle = FreeForAllStyle.MIMIC_AND_FLIP,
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
    val winnerTeam: Team? = null
) {
    val currentTeam: Team
        get() = teams.getOrElse(currentTeamIndex) { teams.first() }

    val currentSpeakerName: String
        get() = when (mode) {
            GameMode.ONE_ON_ONE_COOP -> if (roundNumber % 2 == 1) playerOneName else playerTwoName
            GameMode.ONE_ON_ONE_VS -> currentTeam.name
            GameMode.COMPETITIVE -> currentTeam.name
            GameMode.FREE_FOR_ALL -> "Speaker"
        }

    val currentGuesserName: String
        get() = when (mode) {
            GameMode.ONE_ON_ONE_COOP -> if (roundNumber % 2 == 1) playerTwoName else playerOneName
            GameMode.ONE_ON_ONE_VS -> teams.getOrElse((currentTeamIndex + 1) % teams.size) { currentTeam }.name
            GameMode.COMPETITIVE -> currentTeam.name
            GameMode.FREE_FOR_ALL -> "Everyone"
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

    private val audioDir = File(application.cacheDir, "audio").apply { mkdirs() }
    private val ttsManager = TtsManager(application)
    private val voiceRecorder = VoiceRecorder()
    private val audioPlayer = AudioPlayer()
    val soundEffects = SoundEffects()
    val haptics = HapticEngine(application)

    private val _uiState = MutableStateFlow(GameUiState())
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
                teams = it.teams.map { t -> t.copy(score = 0) },
                targetScore = it.targetScore,
                playerOneName = it.playerOneName,
                playerTwoName = it.playerTwoName,
                oneOnOneCoopSelected = it.oneOnOneCoopSelected
            )
        }
    }

    fun openOneOnOneSetup() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                screen = GameScreen.ONE_ON_ONE_SETUP,
                winnerTeam = null
            )
        }
    }

    fun openCompetitiveSetup() {
        stopAllAudioAndTimers()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                screen = GameScreen.COMPETITIVE_SETUP,
                mode = GameMode.COMPETITIVE,
                teams = it.teams.map { t -> t.copy(score = 0) },
                winnerTeam = null
            )
        }
    }

    fun openFreeForAllSetup() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        haptics.pageTransition()
        _uiState.update {
            it.copy(
                screen = GameScreen.FREE_FOR_ALL_SETUP,
                mode = GameMode.FREE_FOR_ALL,
                selectedCategory = null,
                rolledWordCount = null,
                secretPhrase = "",
                hasKnownPhraseText = false,
                recordError = null,
                synthError = null
            )
        }
    }

    // --- 1-on-1 Setup ---

    fun setOneOnOneCoop(coop: Boolean) {
        haptics.tap()
        _uiState.update { it.copy(oneOnOneCoopSelected = coop) }
    }

    fun updatePlayerOneName(name: String) {
        _uiState.update { it.copy(playerOneName = name) }
    }

    fun updatePlayerTwoName(name: String) {
        _uiState.update { it.copy(playerTwoName = name) }
    }

    fun startOneOnOneMatch() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        haptics.pageTransition()
        _uiState.update { state ->
            val p1 = state.playerOneName.trim().ifEmpty { "Player 1" }
            val p2 = state.playerTwoName.trim().ifEmpty { "Player 2" }
            val chosenMode = if (state.oneOnOneCoopSelected) GameMode.ONE_ON_ONE_COOP else GameMode.ONE_ON_ONE_VS
            val soloTeams = listOf(
                Team(0, p1, Color(0xFF00F5D4), 0),
                Team(1, p2, Color(0xFFFF3CAC), 0)
            )
            state.copy(
                mode = chosenMode,
                playerOneName = p1,
                playerTwoName = p2,
                teams = soloTeams,
                coopScore = 0,
                streakCount = 0,
                bestStreak = 0,
                currentTeamIndex = 0,
                roundNumber = 1,
                usedPhrases = emptySet(),
                winnerTeam = null,
                selectedCategory = null,
                rolledWordCount = null,
                screen = GameScreen.TOPIC_WHEEL
            )
        }
    }

    // --- Competitive Setup ---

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

    fun startCompetitiveMatch() {
        stopAllAudioAndTimers()
        clearTurnAudioState()
        haptics.pageTransition()
        _uiState.update { state ->
            val cleanTeams = state.teams.mapIndexed { idx, team ->
                team.copy(
                    name = team.name.trim().ifEmpty { "Team ${idx + 1}" },
                    score = 0
                )
            }
            state.copy(
                mode = GameMode.COMPETITIVE,
                teams = cleanTeams,
                streakCount = 0,
                bestStreak = 0,
                currentTeamIndex = 0,
                roundNumber = 1,
                usedPhrases = emptySet(),
                winnerTeam = null,
                selectedCategory = null,
                rolledWordCount = null,
                screen = GameScreen.TOPIC_WHEEL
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
            val res = voiceRecorder.stopAndProcess(
                outputDir = audioDir,
                rawFileName = "player_slur_raw.wav",
                flippedFileName = "player_flipped_forward.wav"
            )
            haptics.recordStop()
            res.fold(
                onSuccess = { rec ->
                    soundEffects.playPop()
                    haptics.pageTransition()
                    _uiState.update {
                        it.copy(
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

    // --- Playback Controls ---

    fun setPlaybackSpeed(speed: Float) {
        haptics.tap()
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun togglePlayPromptReverse() {
        haptics.tap()
        val state = _uiState.value
        if (state.playingTag == "prompt_rev") {
            audioPlayer.stop()
            return
        }
        state.promptReverseFile?.let { file ->
            audioPlayer.play(file, "prompt_rev", speed = state.playbackSpeed)
        }
    }

    fun togglePlayHowItShouldHaveSounded() {
        haptics.tap()
        val state = _uiState.value
        if (state.playingTag == "should_sound") {
            audioPlayer.stop()
            return
        }
        // Free Play -> REVEAL ANSWER plays the original forward recording;
        // Competitive / 1-on-1 -> HOW IT SHOULD HAVE SOUNDED plays the AI reversed clip!
        val file = if (state.mode == GameMode.FREE_FOR_ALL) {
            state.promptForwardFile
        } else {
            state.promptReverseFile
        }
        file?.let { audioPlayer.play(it, "should_sound", speed = 1.0f) }
    }

    fun togglePlayFlippedForTeam() {
        haptics.tap()
        val state = _uiState.value
        if (state.playingTag == "team_flipped") {
            audioPlayer.stop()
            return
        }
        // Start the 30-second countdown the very first time they tap Play on the Guess screen!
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
        if (state.playingTag == "comedy_raw") {
            audioPlayer.stop()
            return
        }
        state.recordedAudio?.rawFile?.let { file ->
            audioPlayer.play(file, "comedy_raw", speed = 1.0f)
        }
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
                resolveRound(won = false, timedOut = true)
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
            resolveRound(won = true, timedOut = false)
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
        resolveRound(won = false, timedOut = false)
    }

    fun judgeRoundManually(won: Boolean) {
        resolveRound(won = won, timedOut = false)
    }

    private fun resolveRound(won: Boolean, timedOut: Boolean) {
        val stateBefore = _uiState.value
        val elapsedSec = if (won && stateBefore.timerStartedAtMs > 0L) {
            ((System.currentTimeMillis() - stateBefore.timerStartedAtMs) / 1000f).coerceIn(0.4f, 30.0f)
        } else null

        stopAllAudioAndTimers()
        if (won) {
            soundEffects.playSuccessFanfare()
            haptics.winCelebration()
        } else {
            soundEffects.playFailBuzzer()
            haptics.wrongBuzz()
        }

        _uiState.update { state ->
            val nextStreak = if (won) state.streakCount + 1 else 0
            val nextBest = maxOf(state.bestStreak, nextStreak)
            val nextCoopScore = if (won && state.mode == GameMode.ONE_ON_ONE_COOP) {
                state.coopScore + 1
            } else {
                state.coopScore
            }

            val updatedTeams = if (won && (state.mode == GameMode.COMPETITIVE || state.mode == GameMode.ONE_ON_ONE_VS)) {
                state.teams.mapIndexed { idx, team ->
                    if (idx == state.currentTeamIndex) team.copy(score = team.score + 1) else team
                }
            } else {
                state.teams
            }

            val winner = when {
                state.targetScore == null -> null
                state.mode == GameMode.ONE_ON_ONE_COOP && nextCoopScore >= state.targetScore ->
                    Team(0, "${state.playerOneName} & ${state.playerTwoName}", Color(0xFF00F5D4), nextCoopScore)
                (state.mode == GameMode.COMPETITIVE || state.mode == GameMode.ONE_ON_ONE_VS) ->
                    updatedTeams.firstOrNull { it.score >= state.targetScore }
                else -> null
            }

            state.copy(
                teams = updatedTeams,
                coopScore = nextCoopScore,
                streakCount = nextStreak,
                bestStreak = nextBest,
                solveTimeSec = elapsedSec,
                lastRoundWon = won,
                timedOut = timedOut,
                winnerTeam = winner,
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

    // --- Comedy Replay & Next Turn ---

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

    fun nextTurn() {
        stopAllAudioAndTimers()
        val state = _uiState.value

        if (state.mode == GameMode.FREE_FOR_ALL) {
            openFreeForAllSetup()
            return
        }

        if (state.winnerTeam != null) {
            soundEffects.playSuccessFanfare()
            haptics.winCelebration()
            _uiState.update { it.copy(screen = GameScreen.VICTORY) }
            return
        }

        haptics.pageTransition()
        clearTurnAudioState()
        val nextIdx = (state.currentTeamIndex + 1) % state.teams.size
        val nextRound = if (state.mode == GameMode.ONE_ON_ONE_COOP) {
            state.roundNumber + 1
        } else if (nextIdx == 0) {
            state.roundNumber + 1
        } else {
            state.roundNumber
        }

        _uiState.update {
            it.copy(
                currentTeamIndex = nextIdx,
                roundNumber = nextRound,
                selectedCategory = null,
                rolledWordCount = null,
                secretPhrase = "",
                screen = GameScreen.TOPIC_WHEEL
            )
        }
    }

    fun rematch() {
        haptics.tap()
        when (_uiState.value.mode) {
            GameMode.ONE_ON_ONE_COOP, GameMode.ONE_ON_ONE_VS -> startOneOnOneMatch()
            GameMode.COMPETITIVE -> startCompetitiveMatch()
            GameMode.FREE_FOR_ALL -> openFreeForAllSetup()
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

    override fun onCleared() {
        stopAllAudioAndTimers()
        ttsManager.release()
        super.onCleared()
    }
}
