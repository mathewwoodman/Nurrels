package com.nurrels.game.viewmodel

import android.app.Application
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nurrels.game.audio.AudioPlayer
import com.nurrels.game.audio.PhraseMatcher
import com.nurrels.game.audio.RecordedAudio
import com.nurrels.game.audio.SoundEffects
import com.nurrels.game.audio.SpeechGuessEngine
import com.nurrels.game.audio.SynthesizedAudio
import com.nurrels.game.audio.TtsManager
import com.nurrels.game.audio.VoiceRecorder
import com.nurrels.game.data.GameCategory
import com.nurrels.game.data.WordBank
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class GameScreen {
    HOME,
    COMPETITIVE_SETUP,
    FREE_FOR_ALL_SETUP,
    TOPIC_WHEEL,
    DICE_ROLL,
    AI_PROMPT,
    RECORD_BACKWARDS,
    TEAM_GUESS,
    COMEDY_REPLAY,
    VICTORY
}

enum class GameMode {
    COMPETITIVE,
    FREE_FOR_ALL
}

enum class FreeForAllStyle {
    MIMIC_AND_FLIP,   // Hear in reverse -> mimic backwards -> team guesses flipped-forward -> comedy slur
    DIRECT_REVERSE    // Say anything -> team guesses straight from reversed clip -> reveal original
}

data class Team(
    val id: Int,
    val name: String,
    val color: Color,
    val score: Int = 0
)

data class GameUiState(
    val screen: GameScreen = GameScreen.HOME,
    val mode: GameMode = GameMode.COMPETITIVE,

    // Competitive setup & state
    val teams: List<Team> = defaultTeams(),
    val targetScore: Int? = 3, // 3, 5, or null (Endless)
    val currentTeamIndex: Int = 0,
    val roundNumber: Int = 1,
    val usedPhrases: Set<String> = emptySet(),

    // Current turn data
    val selectedCategory: GameCategory? = null,
    val rolledWordCount: Int? = null,
    val secretPhrase: String = "",
    val hasKnownPhraseText: Boolean = true,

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
    val recordingElapsedMs: Long = 0L,
    val liveWaveBars: List<Float> = emptyList(),
    val recordedAudio: RecordedAudio? = null,
    val recordError: String? = null,

    // Playback state
    val playingTag: String? = null,
    val playbackProgress: Float = 0f,

    // Team guessing state
    val isListeningForGuess: Boolean = false,
    val liveTranscript: String = "",
    val lastGuessFeedback: String? = null,
    val guessAttempts: Int = 0,
    val maxGuessAttempts: Int = 3,
    val lastRoundWon: Boolean = false,
    val winningGuessText: String = "",
    val winnerTeam: Team? = null
) {
    val currentTeam: Team
        get() = teams.getOrElse(currentTeamIndex) { teams.first() }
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
    private val speechEngine = SpeechGuessEngine(application)
    val soundEffects = SoundEffects()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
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
        viewModelScope.launch {
            speechEngine.isListening.collect { listening ->
                _uiState.update { it.copy(isListeningForGuess = listening) }
            }
        }
        viewModelScope.launch {
            speechEngine.partialText.collect { text ->
                if (text.isNotBlank()) {
                    _uiState.update { it.copy(liveTranscript = text) }
                }
            }
        }
    }

    // --- Navigation ---

    fun goHome() {
        stopAllAudio()
        _uiState.update {
            GameUiState(
                screen = GameScreen.HOME,
                teams = it.teams.map { t -> t.copy(score = 0) },
                targetScore = it.targetScore
            )
        }
    }

    fun openCompetitiveSetup() {
        stopAllAudio()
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
        stopAllAudio()
        clearTurnAudioState()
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

    // --- Competitive Setup ---

    fun updateTeamName(teamId: Int, name: String) {
        _uiState.update { state ->
            state.copy(
                teams = state.teams.map { if (it.id == teamId) it.copy(name = name) else it }
            )
        }
    }

    fun addTeam() {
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
        _uiState.update { state ->
            if (state.teams.size <= 2) return@update state
            state.copy(teams = state.teams.filterNot { it.id == teamId })
        }
    }

    fun setTargetScore(target: Int?) {
        _uiState.update { it.copy(targetScore = target) }
    }

    fun startCompetitiveMatch() {
        stopAllAudio()
        clearTurnAudioState()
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

    // --- Competitive: Topic Wheel & Dice ---

    fun onTopicLanded(category: GameCategory) {
        soundEffects.playLandChime()
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun proceedToDiceRoll() {
        stopAllAudio()
        _uiState.update {
            it.copy(
                rolledWordCount = null,
                screen = GameScreen.DICE_ROLL
            )
        }
    }

    fun onDiceRolled(wordCount: Int) {
        soundEffects.playLandChime()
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
                promptReverseFile = null
            )
        }

        synthesizePhrase(phrase)
    }

    fun proceedToAiPrompt() {
        stopAllAudio()
        _uiState.update { it.copy(screen = GameScreen.AI_PROMPT) }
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
                            promptReverseWave = audio.reverseWaveform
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
        val phrase = _uiState.value.secretPhrase
        if (phrase.isNotBlank()) {
            synthesizePhrase(phrase)
        }
    }

    // --- Free-For-All Flow ---

    fun setFreeForAllStyle(style: FreeForAllStyle) {
        _uiState.update { it.copy(ffaStyle = style) }
    }

    fun setFreeForAllInputMode(useVoice: Boolean) {
        stopAllAudio()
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
        stopAllAudio()
        clearTurnAudioState()

        val style = _uiState.value.ffaStyle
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
                    _uiState.update { state ->
                        if (style == FreeForAllStyle.DIRECT_REVERSE) {
                            // Play the AI's reversed audio directly for the room to guess
                            val directAudio = RecordedAudio(
                                rawFile = audio.forwardFile,
                                flippedFile = audio.reverseFile,
                                rawWaveform = audio.forwardWaveform,
                                flippedWaveform = audio.reverseWaveform,
                                durationMs = audio.durationMs
                            )
                            state.copy(
                                isSynthesizing = false,
                                promptForwardFile = audio.forwardFile,
                                promptReverseFile = audio.reverseFile,
                                promptForwardWave = audio.forwardWaveform,
                                promptReverseWave = audio.reverseWaveform,
                                recordedAudio = directAudio,
                                guessAttempts = 0,
                                lastGuessFeedback = null,
                                liveTranscript = "",
                                screen = GameScreen.TEAM_GUESS
                            )
                        } else {
                            state.copy(
                                isSynthesizing = false,
                                promptForwardFile = audio.forwardFile,
                                promptReverseFile = audio.reverseFile,
                                promptForwardWave = audio.forwardWaveform,
                                promptReverseWave = audio.reverseWaveform,
                                screen = GameScreen.AI_PROMPT
                            )
                        }
                    }
                },
                onFailure = { err ->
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
        stopAllAudio()
        _uiState.update { it.copy(recordError = null) }
        val ok = voiceRecorder.startRecording()
        if (!ok) {
            _uiState.update { it.copy(recordError = "Couldn't access microphone — check permission.") }
        }
    }

    fun stopFfaVoiceRecording(optionalLabel: String) {
        viewModelScope.launch {
            val res = voiceRecorder.stopAndProcess(
                outputDir = audioDir,
                rawFileName = "ffa_source_forward.wav",
                flippedFileName = "ffa_source_reverse.wav"
            )
            res.fold(
                onSuccess = { rec ->
                    val label = optionalLabel.trim()
                    val style = _uiState.value.ffaStyle
                    soundEffects.playPop()
                    _uiState.update { state ->
                        if (style == FreeForAllStyle.DIRECT_REVERSE) {
                            state.copy(
                                secretPhrase = label,
                                hasKnownPhraseText = label.isNotEmpty(),
                                promptForwardFile = rec.rawFile,
                                promptReverseFile = rec.flippedFile,
                                promptForwardWave = rec.rawWaveform,
                                promptReverseWave = rec.flippedWaveform,
                                recordedAudio = rec,
                                guessAttempts = 0,
                                lastGuessFeedback = null,
                                liveTranscript = "",
                                screen = GameScreen.TEAM_GUESS
                            )
                        } else {
                            state.copy(
                                secretPhrase = label,
                                hasKnownPhraseText = label.isNotEmpty(),
                                promptForwardFile = rec.rawFile,
                                promptReverseFile = rec.flippedFile,
                                promptForwardWave = rec.rawWaveform,
                                promptReverseWave = rec.flippedWaveform,
                                recordedAudio = null,
                                screen = GameScreen.AI_PROMPT
                            )
                        }
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(recordError = err.message ?: "Recording failed") }
                }
            )
        }
    }

    // --- Playback Controls ---

    fun setPlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun togglePlayPromptForward() {
        val state = _uiState.value
        if (state.playingTag == "prompt_fwd") {
            audioPlayer.stop()
            return
        }
        state.promptForwardFile?.let { file ->
            audioPlayer.play(file, "prompt_fwd", speed = state.playbackSpeed)
        }
    }

    fun togglePlayPromptReverse() {
        val state = _uiState.value
        if (state.playingTag == "prompt_rev") {
            audioPlayer.stop()
            return
        }
        state.promptReverseFile?.let { file ->
            audioPlayer.play(file, "prompt_rev", speed = state.playbackSpeed)
        }
    }

    fun togglePlayFlippedForTeam() {
        val state = _uiState.value
        if (state.playingTag == "team_flipped") {
            audioPlayer.stop()
            return
        }
        state.recordedAudio?.flippedFile?.let { file ->
            audioPlayer.play(file, "team_flipped", speed = 1.0f)
        }
    }

    fun togglePlayRawSlur() {
        val state = _uiState.value
        if (state.playingTag == "comedy_raw") {
            audioPlayer.stop()
            return
        }
        state.recordedAudio?.rawFile?.let { file ->
            audioPlayer.play(file, "comedy_raw", speed = 1.0f)
        }
    }

    // --- Recording Backwards Attempt ---

    fun proceedToRecordBackwards() {
        stopAllAudio()
        _uiState.update {
            it.copy(
                recordedAudio = null,
                recordError = null,
                liveWaveBars = emptyList(),
                recordingElapsedMs = 0L,
                screen = GameScreen.RECORD_BACKWARDS
            )
        }
    }

    fun toggleRecordBackwards() {
        if (_uiState.value.isRecording) {
            viewModelScope.launch {
                val res = voiceRecorder.stopAndProcess(
                    outputDir = audioDir,
                    rawFileName = "player_slur_raw.wav",
                    flippedFileName = "player_flipped_forward.wav"
                )
                res.fold(
                    onSuccess = { rec ->
                        soundEffects.playPop()
                        _uiState.update {
                            it.copy(
                                recordedAudio = rec,
                                recordError = null
                            )
                        }
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(recordError = err.message ?: "Recording too short — try again!")
                        }
                    }
                )
            }
        } else {
            stopAllAudio()
            _uiState.update {
                it.copy(
                    recordedAudio = null,
                    recordError = null
                )
            }
            val started = voiceRecorder.startRecording()
            if (!started) {
                _uiState.update {
                    it.copy(recordError = "Microphone could not start. Check audio permission.")
                }
            }
        }
    }

    fun lockInRecordingForTeam() {
        stopAllAudio()
        _uiState.update {
            it.copy(
                guessAttempts = 0,
                lastGuessFeedback = null,
                liveTranscript = "",
                lastRoundWon = false,
                winningGuessText = "",
                screen = GameScreen.TEAM_GUESS
            )
        }
    }

    // --- Team Guessing ---

    fun toggleVoiceGuess() {
        if (_uiState.value.isListeningForGuess) {
            speechEngine.stopListening()
            return
        }
        audioPlayer.stop()
        _uiState.update { it.copy(lastGuessFeedback = null, liveTranscript = "") }

        speechEngine.startListening(
            onResults = { candidates ->
                evaluateGuessCandidates(candidates)
            },
            onError = { message ->
                _uiState.update { it.copy(lastGuessFeedback = message) }
            }
        )
    }

    fun submitTypedGuess(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        evaluateGuessCandidates(listOf(clean))
    }

    private fun evaluateGuessCandidates(candidates: List<String>) {
        val state = _uiState.value
        if (!state.hasKnownPhraseText || state.secretPhrase.isBlank()) {
            // No typed answer in Free-For-All voice mode: show what they said so host can judge!
            _uiState.update {
                it.copy(
                    liveTranscript = candidates.firstOrNull().orEmpty(),
                    lastGuessFeedback = "Heard \"${candidates.firstOrNull().orEmpty()}\" — tap Got It or Missed below!"
                )
            }
            return
        }

        val match = PhraseMatcher.matchGuess(state.secretPhrase, candidates)
        if (match.isMatch) {
            resolveRound(won = true, guessText = match.bestCandidate)
        } else {
            val nextAttempts = state.guessAttempts + 1
            if (nextAttempts >= state.maxGuessAttempts) {
                resolveRound(won = false, guessText = match.bestCandidate)
            } else {
                soundEffects.playFailBuzzer()
                val remaining = state.maxGuessAttempts - nextAttempts
                _uiState.update {
                    it.copy(
                        guessAttempts = nextAttempts,
                        liveTranscript = match.bestCandidate,
                        lastGuessFeedback = "Not quite! Heard \"${match.bestCandidate}\" ($remaining ${if (remaining == 1) "try" else "tries"} left)"
                    )
                }
            }
        }
    }

    fun judgeRoundManually(won: Boolean) {
        resolveRound(won = won, guessText = _uiState.value.liveTranscript)
    }

    private fun resolveRound(won: Boolean, guessText: String) {
        stopAllAudio()
        if (won) {
            soundEffects.playSuccessFanfare()
        } else {
            soundEffects.playFailBuzzer()
        }

        _uiState.update { state ->
            val updatedTeams = if (won && state.mode == GameMode.COMPETITIVE) {
                state.teams.mapIndexed { idx, team ->
                    if (idx == state.currentTeamIndex) team.copy(score = team.score + 1) else team
                }
            } else {
                state.teams
            }

            val winner = if (state.mode == GameMode.COMPETITIVE && state.targetScore != null) {
                updatedTeams.firstOrNull { it.score >= state.targetScore }
            } else {
                null
            }

            state.copy(
                teams = updatedTeams,
                lastRoundWon = won,
                winningGuessText = guessText,
                winnerTeam = winner,
                screen = GameScreen.COMEDY_REPLAY
            )
        }
    }

    // --- Comedy Replay & Next Turn ---

    fun buildShareSlurIntent(): Intent? {
        val file = _uiState.value.recordedAudio?.rawFile ?: return null
        if (!file.exists()) return null
        val app = getApplication<Application>()
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "Listen to my backwards attempt in Nurrels! 😂"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun nextTurn() {
        stopAllAudio()
        val state = _uiState.value

        if (state.mode == GameMode.FREE_FOR_ALL) {
            openFreeForAllSetup()
            return
        }

        if (state.winnerTeam != null) {
            soundEffects.playSuccessFanfare()
            _uiState.update { it.copy(screen = GameScreen.VICTORY) }
            return
        }

        clearTurnAudioState()
        val nextIdx = (state.currentTeamIndex + 1) % state.teams.size
        val nextRound = if (nextIdx == 0) state.roundNumber + 1 else state.roundNumber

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
        startCompetitiveMatch()
    }

    fun stopAllAudio() {
        audioPlayer.stop()
        speechEngine.stopListening()
        if (voiceRecorder.isRecording.value) {
            voiceRecorder.cancelRecording()
        }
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
                isSynthesizing = false
            )
        }
    }

    override fun onCleared() {
        stopAllAudio()
        ttsManager.release()
        super.onCleared()
    }
}
