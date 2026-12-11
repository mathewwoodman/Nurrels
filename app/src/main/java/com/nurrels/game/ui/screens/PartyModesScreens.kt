package com.nurrels.game.ui.screens

import android.content.Intent
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurrels.game.R
import com.nurrels.game.data.KaraokeSongbook
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VisibilityOff
import com.nurrels.game.ui.components.categoryVectorIcon
import com.nurrels.game.ui.components.karaokeGenreVectorIcon
import com.nurrels.game.ui.components.AudioWaveformView
import com.nurrels.game.ui.components.ConfettiOverlay
import com.nurrels.game.ui.components.HoldToRecordButton
import com.nurrels.game.ui.components.LiveMicWaveform
import com.nurrels.game.ui.components.NeonActionButton
import com.nurrels.game.ui.components.NeonBackground
import com.nurrels.game.ui.components.RecordingPulseAura
import com.nurrels.game.ui.components.SlurDisplayFontFamily
import com.nurrels.game.ui.components.SpriteSheetAnimation
import com.nurrels.game.ui.theme.NurrelsColors
import com.nurrels.game.viewmodel.GameUiState
import com.nurrels.game.viewmodel.GameViewModel
import kotlin.math.roundToInt

// =============================================================================
// 1. BACKWARDS KARAOKE (CHOIR STUDIO)
// =============================================================================

@Composable
fun KaraokeSourceScreen(
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = NurrelsColors.Magenta, secondaryAccent = NurrelsColors.Cyan) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = "Karaoke",
                kicker = "Sing it backwards. Build a cursed choir.",
                onBack = { viewModel.goHome() }
            )

            Spacer(Modifier.height(26.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                VisualModeBanner(
                    title = "MIXTAPE",
                    subtitle = "Pick a music genre & sing a famous lyric line (up to 20s).",
                    artworkRes = R.drawable.mode_mixtape,
                    accentColor = NurrelsColors.Cyan,
                    bannerHeight = 152.dp,
                    onClick = { viewModel.selectKaraokeSource(isMixtape = true) }
                )

                VisualModeBanner(
                    title = "FREESTYLE",
                    subtitle = "Belt out any song line you like — up to 20 seconds.",
                    artworkRes = R.drawable.mode_freestyle,
                    accentColor = NurrelsColors.Magenta,
                    bannerHeight = 152.dp,
                    onClick = { viewModel.selectKaraokeSource(isMixtape = false) }
                )
            }
        }
    }
}

@Composable
fun KaraokeGenreScreen(
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = NurrelsColors.Magenta, secondaryAccent = NurrelsColors.Gold) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = "Pick a Genre",
                kicker = "64 iconic bangers ready to ruin",
                onBack = { viewModel.handleSystemBack() }
            )

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KaraokeSongbook.genres.chunked(2).forEach { rowGenres ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowGenres.forEach { genre ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(114.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                genre.accentColor.copy(alpha = 0.24f),
                                                NurrelsColors.Surface.copy(alpha = 0.92f)
                                            )
                                        )
                                    )
                                    .border(1.5.dp, genre.accentColor.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                                    .clickable { viewModel.selectKaraokeGenre(genre) }
                                    .padding(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Icon(
                                        imageVector = karaokeGenreVectorIcon(genre.id),
                                        contentDescription = null,
                                        tint = genre.accentColor,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = genre.name.uppercase(),
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontFamily = SlurDisplayFontFamily,
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 18.sp,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun KaraokeLeadScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    val accent = state.karaokeGenre?.accentColor ?: NurrelsColors.Magenta
    val recSec = (state.recordingElapsedMs / 1000f).coerceIn(0f, 20f)
    val recProgress = (recSec / 20f).coerceIn(0f, 1f)

    NeonBackground(
        accentColor = if (state.isRecording) Color(0xFFFF1E4D) else accent,
        secondaryAccent = NurrelsColors.Purple
    ) {
        RecordingPulseAura(isActive = state.isRecording)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Mic, null, tint = NurrelsColors.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "LEAD VOCALIST",
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Song prompt or Freestyle hero
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(accent.copy(alpha = 0.22f), NurrelsColors.Surface.copy(alpha = 0.85f))
                            )
                        )
                        .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val song = state.karaokeSong
                    if (state.karaokeIsMixtape && song != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = state.karaokeGenre?.let { karaokeGenreVectorIcon(it.id) } ?: Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${song.title.uppercase()} — ${song.artist.uppercase()}",
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "\"${song.lyric}\"",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontFamily = SlurDisplayFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable { viewModel.shuffleKaraokeSong() }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = NurrelsColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SHUFFLE SONG", color = NurrelsColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Sing it FORWARDS (max 20s) — the choir copies it backwards!",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = "SING ANY LINE",
                            color = Color.White,
                            fontSize = 30.sp,
                            fontFamily = SlurDisplayFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Belt out a chorus forwards — max 20 seconds!",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 20-Second Recording Meter + Walkman Cassette Hub
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MaxDurationProgressBar(
                        progress = if (state.isRecording) recProgress else 0f,
                        elapsedSec = recSec,
                        maxSec = 20,
                        isRecording = state.isRecording,
                        accentColor = accent
                    )

                    if (state.isRecording) {
                        Spacer(Modifier.height(8.dp))
                        LiveMicWaveform(
                            bars = state.liveWaveBars,
                            color = NurrelsColors.Coral,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    var kLeadLatched by remember { mutableStateOf(false) }
                    HoldToRecordButton(
                        isRecording = state.isRecording,
                        isProcessing = state.isProcessingRecording,
                        buttonSize = 114.dp,
                        reelSize = 244.dp,
                        glowColor = accent,
                        liveWaveBars = state.liveWaveBars,
                        onEnsureMicPermission = onEnsureMicPermission,
                        onStartRecording = { viewModel.startKaraokeRecord(isLead = true) },
                        onCompleteRecording = { viewModel.stopKaraokeLeadRecord() },
                        onCancelRecording = { viewModel.cancelActiveRecording() },
                        onLatchedChange = { kLeadLatched = it }
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = when {
                            state.isProcessingRecording -> "REVERSING VOCALS..."
                            state.isRecording && kLeadLatched -> "REC ${String.format("%.1fs", recSec)} / 20.0s — TAP STOP"
                            state.isRecording -> "REC ${String.format("%.1fs", recSec)} / 20.0s — RELEASE OR TAP STOP"
                            else -> "TAP OR HOLD TO SING (MAX 20s)"
                        },
                        color = if (state.isRecording) NurrelsColors.Coral else Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp
                    )

                    state.recordError?.let { err ->
                        Spacer(Modifier.height(6.dp))
                        Text(err, color = NurrelsColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun KaraokePassScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val choirCount = (state.karaokeTracks.size - 1).coerceAtLeast(0)
    val nextSingerNum = choirCount + 1

    NeonBackground(accentColor = NurrelsColors.Magenta, secondaryAccent = NurrelsColors.Gold) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Mic, null, tint = NurrelsColors.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "CHOIR: $choirCount RECORDED",
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(8.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.mascot_plain),
                        contentDescription = "SLUR Mascot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(136.dp)
                            .aspectRatio(418f / 282f)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = if (choirCount == 0) "LEAD VOCAL LOCKED IN!" else "SINGER $choirCount RECORDED!",
                        color = NurrelsColors.Cyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "PASS TO SINGER $nextSingerNum",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Keep passing around as many singers as you want — hit That's a Wrap whenever you're ready to hear the choir!",
                        color = NurrelsColors.TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NeonActionButton(
                        text = "+ SINGER $nextSingerNum — STEP UP!",
                        onClick = { viewModel.proceedToKaraokeSinger() },
                        gradient = listOf(NurrelsColors.Cyan, NurrelsColors.Magenta),
                        textColor = Color.White,
                        height = 62.dp
                    )

                    if (choirCount >= 1) {
                        NeonActionButton(
                            text = "THAT'S A WRAP! MIX CHOIR ($choirCount)",
                            onClick = { viewModel.finishKaraokeToMixer() },
                            gradient = listOf(NurrelsColors.Gold, Color(0xFFF77F00)),
                            textColor = Color(0xFF1A0E00),
                            height = 60.dp,
                            leadingContent = {
                                Icon(Icons.Rounded.PlayArrow, null, tint = Color(0xFF1A0E00), modifier = Modifier.size(22.dp))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KaraokeSingerScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    val singerNum = state.karaokeTracks.size.coerceAtLeast(1)
    var singerName by remember(singerNum) { mutableStateOf("") }
    val recSec = (state.recordingElapsedMs / 1000f).coerceIn(0f, 20f)
    val recProgress = (recSec / 20f).coerceIn(0f, 1f)

    NeonBackground(
        accentColor = if (state.isRecording) Color(0xFFFF1E4D) else NurrelsColors.Cyan,
        secondaryAccent = NurrelsColors.Magenta
    ) {
        RecordingPulseAura(isActive = state.isRecording)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Mic, null, tint = NurrelsColors.Cyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "SINGER $singerNum",
                            color = NurrelsColors.Cyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "LISTEN & SING IT BACK",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = singerName,
                        onValueChange = { singerName = it },
                        placeholder = { Text("Singer $singerNum (optional name)", color = NurrelsColors.TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NurrelsColors.Cyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedContainerColor = NurrelsColors.Surface.copy(alpha = 0.72f),
                            unfocusedContainerColor = NurrelsColors.Surface.copy(alpha = 0.56f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(14.dp))

                    AudioPlayCard(
                        title = "PLAY REVERSE VOCAL",
                        isPlaying = state.playingTag == "prompt_rev",
                        progress = if (state.playingTag == "prompt_rev") state.playbackProgress else 0f,
                        waveform = state.promptReverseWave,
                        accentColor = NurrelsColors.Magenta,
                        icon = Icons.Rounded.FastRewind,
                        playbackSpeed = state.playbackSpeed,
                        onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                        onClick = { viewModel.togglePlayPromptReverse() }
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Headphones, null, tint = NurrelsColors.Cyan, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Listen above, then mimic the backwards gibberish!",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MaxDurationProgressBar(
                        progress = if (state.isRecording) recProgress else 0f,
                        elapsedSec = recSec,
                        maxSec = 20,
                        isRecording = state.isRecording,
                        accentColor = NurrelsColors.Coral
                    )

                    if (state.isRecording) {
                        Spacer(Modifier.height(6.dp))
                        LiveMicWaveform(
                            bars = state.liveWaveBars,
                            color = NurrelsColors.Coral,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    var kSingerLatched by remember { mutableStateOf(false) }
                    val kMicUnlocked = state.hasListenedReverseThisRound
                    HoldToRecordButton(
                        isRecording = state.isRecording,
                        isProcessing = state.isProcessingRecording,
                        enabled = kMicUnlocked,
                        buttonSize = 112.dp,
                        reelSize = 236.dp,
                        glowColor = NurrelsColors.Coral,
                        liveWaveBars = state.liveWaveBars,
                        onEnsureMicPermission = onEnsureMicPermission,
                        onStartRecording = { viewModel.startKaraokeRecord(isLead = false) },
                        onCompleteRecording = { viewModel.stopKaraokeSingerRecord(singerName) },
                        onCancelRecording = { viewModel.cancelActiveRecording() },
                        onLatchedChange = { kSingerLatched = it }
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = when {
                            state.isProcessingRecording -> "FLIPPING VOCAL..."
                            state.isRecording && kSingerLatched -> "REC ${String.format("%.1fs", recSec)} / 20.0s — TAP STOP"
                            state.isRecording -> "REC ${String.format("%.1fs", recSec)} / 20.0s — RELEASE OR TAP STOP"
                            !kMicUnlocked -> "PLAY THE REVERSE CLIP FIRST"
                            else -> "TAP OR HOLD TO SING BACKWARDS"
                        },
                        color = when {
                            state.isRecording -> NurrelsColors.Coral
                            !kMicUnlocked -> NurrelsColors.TextMuted
                            else -> Color.White
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp
                    )

                    state.recordError?.let { err ->
                        Spacer(Modifier.height(6.dp))
                        Text(err, color = NurrelsColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun KaraokeMixerScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val context = LocalContext.current
    val selectedCount = state.karaokeTracks.count { it.selectedForChoir }
    val isPlayingChoir = state.playingTag == "karaoke_choir"

    NeonBackground(accentColor = NurrelsColors.Magenta, secondaryAccent = NurrelsColors.Gold) {
        ConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Text(
                        text = "CHOIR STUDIO",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                state.karaokeSong?.let { song ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MusicNote, null, tint = NurrelsColors.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${song.title} — ${song.artist}",
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Forwards Choir vs Backwards Demons Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NurrelsColors.Surface.copy(alpha = 0.85f))
                        .padding(4.dp)
                ) {
                    MixerModeTab(
                        label = "FORWARDS CHOIR",
                        selected = !state.karaokePlayBackwards,
                        accent = NurrelsColors.Cyan,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setKaraokeMixerBackwards(false) }
                    )
                    MixerModeTab(
                        label = "BACKWARDS DEMONS",
                        selected = state.karaokePlayBackwards,
                        accent = NurrelsColors.Magenta,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setKaraokeMixerBackwards(true) }
                    )
                }

                Spacer(Modifier.height(14.dp))

                // GIANT PLAY CHOIR BUTTON (MIXES ALL CHECKED TRACKS SIMULTANEOUSLY!)
                NeonActionButton(
                    text = when {
                        state.karaokeIsMixing -> "MIXING CHOIR..."
                        selectedCount == 0 -> "SELECT TRACKS BELOW"
                        isPlayingChoir -> "REPLAY CHOIR ($selectedCount TRACKS)"
                        else -> "PLAY CHOIR ($selectedCount TRACKS)"
                    },
                    enabled = selectedCount > 0 && !state.karaokeIsMixing,
                    onClick = { viewModel.playKaraokeChoir() },
                    gradient = if (state.karaokePlayBackwards) {
                        listOf(NurrelsColors.Magenta, Color(0xFFFF2A54))
                    } else {
                        listOf(NurrelsColors.Cyan, Color(0xFF00B4D8))
                    },
                    textColor = Color(0xFF0A0918),
                    height = 66.dp,
                    leadingContent = {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color(0xFF0A0918), modifier = Modifier.size(24.dp))
                    }
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "MIXER TRACKS — TAP CHECKBOX TO INCLUDE • TAP PLAY TO SOLO",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val dirColor = if (state.karaokePlayBackwards) NurrelsColors.Magenta else NurrelsColors.Cyan
                    state.karaokeTracks.forEach { track ->
                        val isSoloPlaying = state.playingTag == "karaoke_solo_${track.id}"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (track.selectedForChoir) track.color.copy(alpha = 0.16f)
                                    else NurrelsColors.Surface.copy(alpha = 0.72f)
                                )
                                .border(
                                    width = if (isSoloPlaying || track.selectedForChoir) 1.5.dp else 1.dp,
                                    color = if (isSoloPlaying) dirColor else if (track.selectedForChoir) track.color else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Include/Exclude Checkbox
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (track.selectedForChoir) track.color else Color.White.copy(alpha = 0.08f))
                                    .border(1.5.dp, track.color, RoundedCornerShape(9.dp))
                                    .clickable { viewModel.toggleKaraokeTrackSelection(track.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (track.selectedForChoir) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Included",
                                        tint = Color(0xFF0A0918),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.toggleKaraokeTrackSelection(track.id) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = track.label,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (track.isOriginal) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "ORIGINAL",
                                            color = Color(0xFF1A0E00),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(NurrelsColors.Gold)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                AudioWaveformView(
                                    bars = track.waveform,
                                    progress = if (isSoloPlaying) state.playbackProgress else 0f,
                                    isPlaying = isSoloPlaying,
                                    activeColor = dirColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(22.dp)
                                )
                            }

                            Spacer(Modifier.width(10.dp))

                            // Solo Play Button
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(dirColor)
                                    .clickable { viewModel.playKaraokeTrackSolo(track) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = "Solo ${track.label}",
                                    tint = if (state.karaokePlayBackwards) Color.White else Color(0xFF0A0918),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                TextButton(
                    onClick = {
                        val intent = viewModel.buildShareKaraokeChoirIntent()
                        if (intent != null) {
                            context.startActivity(Intent.createChooser(intent, "Share SLUR Choir Mix"))
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Share, null, tint = NurrelsColors.Cyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("SHARE CHOIR MIX", color = NurrelsColors.Cyan, fontWeight = FontWeight.Black, fontSize = 14.sp)
                }

                Spacer(Modifier.height(10.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NeonActionButton(
                    text = "NEW SONG",
                    onClick = { viewModel.openKaraokeSource() },
                    gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8))
                )
                TextButton(onClick = { viewModel.goHome() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Home", color = NurrelsColors.TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MixerModeTab(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else Color.Transparent)
            .border(
                width = if (selected) 1.5.dp else 0.dp,
                color = if (selected) accent else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else NurrelsColors.TextMuted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MaxDurationProgressBar(
    progress: Float,
    elapsedSec: Float,
    maxSec: Int,
    isRecording: Boolean,
    accentColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isRecording) "RECORDING" else "MAX ${maxSec}s",
                color = if (isRecording) NurrelsColors.Coral else NurrelsColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Text(
                text = "${String.format("%.1f", elapsedSec)}s / ${maxSec}s",
                color = if (elapsedSec > maxSec - 3f) NurrelsColors.Coral else NurrelsColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (elapsedSec > maxSec - 4f) listOf(NurrelsColors.Gold, Color(0xFFFF1E4D))
                            else listOf(NurrelsColors.Cyan, accentColor)
                        )
                    )
            )
        }
    }
}

// =============================================================================
// 2. TAPE ROT (BACKWARDS TELEPHONE)
// =============================================================================

@Composable
fun TapeRotSourceScreen(
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = NurrelsColors.Gold, secondaryAccent = NurrelsColors.Magenta) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = "Tape Rot",
                kicker = "Backwards telephone — watch a phrase decay into madness.",
                onBack = { viewModel.goHome() }
            )

            Spacer(Modifier.height(26.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                VisualModeBanner(
                    title = "MIXTAPE",
                    subtitle = "Player 1 gets a surprise phrase from our deck.",
                    artworkRes = R.drawable.mode_mixtape,
                    accentColor = NurrelsColors.Cyan,
                    bannerHeight = 152.dp,
                    onClick = { viewModel.selectTapeRotSource(isMixtape = true) }
                )

                VisualModeBanner(
                    title = "FREESTYLE",
                    subtitle = "Player 1 invents any phrase to start the rot.",
                    artworkRes = R.drawable.mode_freestyle,
                    accentColor = NurrelsColors.Gold,
                    bannerHeight = 152.dp,
                    onClick = { viewModel.selectTapeRotSource(isMixtape = false) }
                )
            }
        }
    }
}

@Composable
fun TapeRotOriginScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    NeonBackground(
        accentColor = if (state.isRecording) Color(0xFFFF1E4D) else NurrelsColors.Gold,
        secondaryAccent = NurrelsColors.Purple
    ) {
        RecordingPulseAura(isActive = state.isRecording)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Album, null, tint = NurrelsColors.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "PLAYER 1 • ORIGIN",
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(NurrelsColors.Surface.copy(alpha = 0.85f))
                        .border(1.5.dp, NurrelsColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.tapeRotIsMixtape && state.tapeRotOriginPhrase.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VisibilityOff, null, tint = Color(0xFFFF6B81), modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "PLAYER 1 ONLY — SAY FORWARDS",
                                color = Color(0xFFFF6B81),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.4.sp
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = state.tapeRotOriginPhrase.uppercase(),
                            color = Color.White,
                            fontSize = 30.sp,
                            fontFamily = SlurDisplayFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            lineHeight = 36.sp,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable { viewModel.shuffleTapeRotPhrase() }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = NurrelsColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SHUFFLE PHRASE", color = NurrelsColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Speak it FORWARDS normally — Player 2 only hears the reverse!",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = "START THE CHAIN",
                            color = Color.White,
                            fontSize = 30.sp,
                            fontFamily = SlurDisplayFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Hold to say any phrase forwards. Everyone else will only hear the backwards decay!",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.isRecording) {
                        LiveMicWaveform(
                            bars = state.liveWaveBars,
                            color = NurrelsColors.Coral,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    var trOrigLatched by remember { mutableStateOf(false) }
                    HoldToRecordButton(
                        isRecording = state.isRecording,
                        isProcessing = state.isProcessingRecording,
                        buttonSize = 116.dp,
                        reelSize = 250.dp,
                        glowColor = NurrelsColors.Gold,
                        liveWaveBars = state.liveWaveBars,
                        onEnsureMicPermission = onEnsureMicPermission,
                        onStartRecording = { viewModel.startTapeRotOriginRecord() },
                        onCompleteRecording = { viewModel.stopTapeRotOriginRecord() },
                        onCancelRecording = { viewModel.cancelActiveRecording() },
                        onLatchedChange = { trOrigLatched = it }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = when {
                            state.isProcessingRecording -> "REVERSING..."
                            state.isRecording && trOrigLatched -> "REC ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — TAP STOP"
                            state.isRecording -> "REC ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — RELEASE OR TAP STOP"
                            else -> "TAP OR HOLD TO RECORD ORIGIN"
                        },
                        color = if (state.isRecording) NurrelsColors.Coral else Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp
                    )
                    state.recordError?.let { err ->
                        Spacer(Modifier.height(6.dp))
                        Text(err, color = NurrelsColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TapeRotPassScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val count = state.tapeRotSteps.size
    val nextPlayer = count + 1

    NeonBackground(accentColor = NurrelsColors.Gold, secondaryAccent = NurrelsColors.Cyan) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Album, null, tint = NurrelsColors.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "CHAIN LENGTH: $count",
                            color = NurrelsColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(8.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.mascot_plain),
                        contentDescription = "SLUR Mascot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(136.dp)
                            .aspectRatio(418f / 282f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "PLAYER $count LOCKED IN!",
                        color = NurrelsColors.Cyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "PASS TO PLAYER $nextPlayer",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "They'll only hear Player $count's backwards slur — and mimic THAT backwards!",
                        color = NurrelsColors.TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NeonActionButton(
                        text = "+ PLAYER $nextPlayer — LISTEN & MIMIC",
                        onClick = { viewModel.proceedToTapeRotMimic() },
                        gradient = listOf(NurrelsColors.Cyan, NurrelsColors.Magenta),
                        textColor = Color.White,
                        height = 62.dp
                    )

                    if (count >= 2) {
                        NeonActionButton(
                            text = "THAT'S A WRAP! PLAY EVOLUTION ($count)",
                            onClick = { viewModel.finishTapeRotToReveal() },
                            gradient = listOf(NurrelsColors.Gold, Color(0xFFF77F00)),
                            textColor = Color(0xFF1A0E00),
                            height = 60.dp,
                            leadingContent = {
                                Icon(Icons.Rounded.PlayArrow, null, tint = Color(0xFF1A0E00), modifier = Modifier.size(22.dp))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TapeRotMimicScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    val playerNum = state.tapeRotSteps.size + 1

    NeonBackground(
        accentColor = if (state.isRecording) Color(0xFFFF1E4D) else NurrelsColors.Cyan,
        secondaryAccent = NurrelsColors.Gold
    ) {
        RecordingPulseAura(isActive = state.isRecording)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Album, null, tint = NurrelsColors.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "PLAYER $playerNum",
                            color = NurrelsColors.Gold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "COPY PLAYER ${playerNum - 1}",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    AudioPlayCard(
                        title = "PLAY BACKWARDS CLIP",
                        isPlaying = state.playingTag == "taperot_prompt",
                        progress = if (state.playingTag == "taperot_prompt") state.playbackProgress else 0f,
                        waveform = state.tapeRotPromptWave,
                        accentColor = NurrelsColors.Magenta,
                        icon = Icons.Rounded.FastRewind,
                        playbackSpeed = state.playbackSpeed,
                        onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                        onClick = { viewModel.playTapeRotPrompt() }
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Headphones, null, tint = NurrelsColors.Magenta, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Listen to the backwards slur & mimic the gibberish!",
                            color = NurrelsColors.TextSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.isRecording) {
                        LiveMicWaveform(
                            bars = state.liveWaveBars,
                            color = NurrelsColors.Coral,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    var trMimicLatched by remember { mutableStateOf(false) }
                    val trMicUnlocked = state.hasListenedTapeRotPrompt
                    HoldToRecordButton(
                        isRecording = state.isRecording,
                        isProcessing = state.isProcessingRecording,
                        enabled = trMicUnlocked,
                        buttonSize = 114.dp,
                        reelSize = 244.dp,
                        glowColor = NurrelsColors.Coral,
                        liveWaveBars = state.liveWaveBars,
                        onEnsureMicPermission = onEnsureMicPermission,
                        onStartRecording = { viewModel.startHoldRecordBackwards() },
                        onCompleteRecording = { viewModel.stopTapeRotMimicRecord() },
                        onCancelRecording = { viewModel.cancelActiveRecording() },
                        onLatchedChange = { trMimicLatched = it }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = when {
                            state.isProcessingRecording -> "ROTTING TAPE..."
                            state.isRecording && trMimicLatched -> "REC ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — TAP STOP"
                            state.isRecording -> "REC ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — RELEASE OR TAP STOP"
                            !trMicUnlocked -> "PLAY THE REVERSE CLIP FIRST"
                            else -> "TAP OR HOLD TO MIMIC"
                        },
                        color = when {
                            state.isRecording -> NurrelsColors.Coral
                            !trMicUnlocked -> NurrelsColors.TextMuted
                            else -> Color.White
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp
                    )
                    state.recordError?.let { err ->
                        Spacer(Modifier.height(6.dp))
                        Text(err, color = NurrelsColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TapeRotRevealScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = NurrelsColors.Gold, secondaryAccent = NurrelsColors.Magenta) {
        ConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Text(
                        text = "TAPE EVOLUTION",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.tapeRotOriginPhrase.isNotBlank()) {
                    Text(
                        text = "ORIGINAL PHRASE",
                        color = NurrelsColors.Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = state.tapeRotOriginPhrase.uppercase(),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                }

                NeonActionButton(
                    text = "PLAY FULL EVOLUTION (${state.tapeRotSteps.size} STEPS)",
                    onClick = { viewModel.playTapeRotFullEvolution() },
                    gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8)),
                    textColor = Color(0xFF0A0918),
                    height = 64.dp,
                    leadingContent = {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color(0xFF0A0918), modifier = Modifier.size(24.dp))
                    }
                )

                Spacer(Modifier.height(18.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.tapeRotSteps.forEach { step ->
                        val isFwd = state.playingTag == "taperot_step_${step.stepNumber}_fwd"
                        val isRev = state.playingTag == "taperot_step_${step.stepNumber}_rev"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(NurrelsColors.Surface.copy(alpha = 0.85f))
                                .border(
                                    width = if (isFwd || isRev) 1.8.dp else 1.dp,
                                    color = if (isRev) NurrelsColors.Magenta else if (isFwd) NurrelsColors.Cyan else step.color.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(step.color.copy(alpha = 0.22f))
                                    .border(1.5.dp, step.color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${step.stepNumber}",
                                    color = step.color,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.label,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(Modifier.height(4.dp))
                                AudioWaveformView(
                                    bars = step.waveform,
                                    progress = if (isFwd || isRev) state.playbackProgress else 0f,
                                    isPlaying = isFwd || isRev,
                                    activeColor = if (isRev) NurrelsColors.Magenta else NurrelsColors.Cyan,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(20.dp)
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isFwd) NurrelsColors.Cyan else NurrelsColors.Cyan.copy(alpha = 0.2f))
                                    .clickable { viewModel.playTapeRotStep(step, backwards = false) }
                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    null,
                                    tint = if (isFwd) Color(0xFF0A0918) else NurrelsColors.Cyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = "Fwd",
                                    color = if (isFwd) Color(0xFF0A0918) else NurrelsColors.Cyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            Spacer(Modifier.width(6.dp))

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isRev) NurrelsColors.Magenta else NurrelsColors.Magenta.copy(alpha = 0.2f))
                                    .clickable { viewModel.playTapeRotStep(step, backwards = true) }
                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.FastRewind,
                                    null,
                                    tint = if (isRev) Color.White else NurrelsColors.Magenta,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = "Slur",
                                    color = if (isRev) Color.White else NurrelsColors.Magenta,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NeonActionButton(
                    text = "NEW CHAIN",
                    onClick = { viewModel.openTapeRotSource() },
                    gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8))
                )
                TextButton(onClick = { viewModel.goHome() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Home", color = NurrelsColors.TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =============================================================================
// 3. 60-SECOND BLITZ (RAPID-FIRE SPEED SPRINT)
// =============================================================================

@Composable
fun BlitzSetupScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    NeonBackground(accentColor = Color(0xFFFF6B35), secondaryAccent = NurrelsColors.Gold) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            SetupSubMenuHeader(
                title = "60s Blitz",
                kicker = "Rapid-fire 1–2 word sprint on one clock.",
                onBack = { viewModel.handleSystemBack() }
            )

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (state.blitzBestScore > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(NurrelsColors.Gold.copy(alpha = 0.14f))
                            .border(1.5.dp, NurrelsColors.Gold.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, null, tint = NurrelsColors.Gold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("BLITZ RECORD", color = NurrelsColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        }
                        Text(
                            text = "${state.blitzBestScore} SOLVED",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(NurrelsColors.Surface.copy(alpha = 0.85f))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CLOCK DURATION",
                        color = NurrelsColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(60, 90, 120).forEach { sec ->
                            val isSel = state.blitzDurationSec == sec
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSel) Color(0xFFFF6B35).copy(alpha = 0.25f)
                                        else Color.White.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        width = if (isSel) 2.dp else 1.dp,
                                        color = if (isSel) Color(0xFFFF6B35) else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.setBlitzDuration(sec) }
                                    .padding(vertical = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${sec}s",
                                    color = if (isSel) Color.White else NurrelsColors.TextSecondary,
                                    fontSize = 24.sp,
                                    fontFamily = SlurDisplayFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            NeonActionButton(
                text = "START BLITZ",
                onClick = { viewModel.startBlitzMatch() },
                gradient = listOf(Color(0xFFFF6B35), NurrelsColors.Gold),
                textColor = Color(0xFF1A0A00),
                height = 64.dp,
                leadingContent = {
                    Icon(Icons.Rounded.Bolt, null, tint = Color(0xFF1A0A00), modifier = Modifier.size(22.dp))
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlitzPlayScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    onEnsureMicPermission: (() -> Unit) -> Unit
) {
    var typedGuess by remember(state.secretPhrase) { mutableStateOf("") }
    val shakeOffset = remember { Animatable(0f) }
    val isUrgent = state.blitzSecondsLeft <= 10

    LaunchedEffect(state.wrongGuessShakeTrigger) {
        if (state.wrongGuessShakeTrigger > 0) {
            for (dx in listOf(-16f, 16f, -10f, 10f, 0f)) {
                shakeOffset.animateTo(dx, tween(38))
            }
        }
    }

    NeonBackground(
        accentColor = if (isUrgent) Color(0xFFFF1E4D) else Color(0xFFFF6B35),
        secondaryAccent = NurrelsColors.Cyan
    ) {
        RecordingPulseAura(isActive = state.isRecording)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top bar: Home | GIANT COUNTDOWN CLOCK | Score pill
            MinimalTopBar(
                onHomeClick = { viewModel.goHome() },
                centerContent = {
                    Text(
                        text = "${state.blitzSecondsLeft}s",
                        color = if (isUrgent) Color(0xFFFF2A54) else NurrelsColors.Gold,
                        fontSize = 34.sp,
                        fontFamily = SlurDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                },
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NurrelsColors.Cyan.copy(alpha = 0.2f),
                        border = BorderStroke(1.5.dp, NurrelsColors.Cyan)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Bolt, null, tint = NurrelsColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${state.blitzScore}",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Category + word-count dots
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    state.selectedCategory?.let { cat ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = categoryVectorIcon(cat.id),
                                contentDescription = null,
                                tint = cat.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = cat.name.uppercase(),
                                color = cat.accentColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.6.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    val words = state.secretPhrase.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        words.forEach { w ->
                            Text(
                                text = "●".repeat(w.length.coerceIn(3, 9)),
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                letterSpacing = 2.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "1. Hear it reversed  •  2. Mimic it  •  3. Guess it flipped",
                    color = NurrelsColors.TextSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (state.isSynthesizing) {
                    CircularProgressIndicator(color = NurrelsColors.Magenta, modifier = Modifier.size(34.dp))
                } else {
                    AudioPlayCard(
                        title = "REVERSE SLUR",
                        isPlaying = state.playingTag == "prompt_rev",
                        progress = if (state.playingTag == "prompt_rev") state.playbackProgress else 0f,
                        waveform = state.promptReverseWave,
                        accentColor = NurrelsColors.Magenta,
                        icon = Icons.Rounded.FastRewind,
                        onClick = { viewModel.togglePlayPromptReverse() }
                    )
                }

                // Walkman Hybrid Tap-or-Hold Mic centered in dual-hub cassette deck (gated until reverse played)
                var blitzLatched by remember { mutableStateOf(false) }
                val blitzMicUnlocked = !state.isSynthesizing && state.hasListenedReverseThisRound
                HoldToRecordButton(
                    isRecording = state.isRecording,
                    isProcessing = state.isProcessingRecording,
                    enabled = blitzMicUnlocked,
                    buttonSize = 90.dp,
                    reelSize = 166.dp,
                    glowColor = NurrelsColors.Coral,
                    liveWaveBars = state.liveWaveBars,
                    onEnsureMicPermission = onEnsureMicPermission,
                    onStartRecording = { viewModel.startHoldRecordBackwards() },
                    onCompleteRecording = { viewModel.releaseBlitzRecordBackwards() },
                    onCancelRecording = { viewModel.cancelActiveRecording() },
                    onLatchedChange = { blitzLatched = it }
                )

                Text(
                    text = when {
                        state.isProcessingRecording -> "FLIPPING..."
                        state.isRecording && blitzLatched -> "REC ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — TAP STOP"
                        state.isRecording -> "REC ${String.format("%.1fs", state.recordingElapsedMs / 1000f)} — RELEASE OR TAP STOP"
                        !state.hasListenedReverseThisRound -> "PLAY THE REVERSE CLIP FIRST"
                        else -> "TAP OR HOLD TO MIMIC (AUTO-PLAYS FLIPPED)"
                    },
                    color = when {
                        state.isRecording -> NurrelsColors.Coral
                        !state.hasListenedReverseThisRound -> NurrelsColors.TextMuted
                        else -> NurrelsColors.TextSecondary
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.9.sp
                )

                // Teal YOUR RECORDING — FLIPPED audio card (dimmed placeholder until recorded)
                if (state.blitzHasRecordedCurrent && state.recordedAudio != null) {
                    AudioPlayCard(
                        title = "YOUR RECORDING — FLIPPED",
                        isPlaying = state.playingTag == "team_flipped",
                        progress = if (state.playingTag == "team_flipped") state.playbackProgress else 0f,
                        waveform = state.recordedAudio?.flippedWaveform.orEmpty(),
                        accentColor = NurrelsColors.Cyan,
                        icon = Icons.Rounded.Refresh,
                        onClick = { viewModel.togglePlayFlippedForTeam() }
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Refresh, null, tint = NurrelsColors.TextMuted, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("YOUR RECORDING — FLIPPED", color = Color.White.copy(alpha = 0.65f), fontSize = 13.5.sp, fontWeight = FontWeight.Black)
                            Text("Record to hear yourself flipped", color = NurrelsColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Fast Guess Input + Submit + Skip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = typedGuess,
                        onValueChange = { typedGuess = it },
                        placeholder = { Text("Type answer...", color = NurrelsColors.TextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (typedGuess.isNotBlank()) {
                                    viewModel.submitBlitzGuess(typedGuess)
                                    typedGuess = ""
                                }
                            }
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NurrelsColors.Cyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                            focusedContainerColor = NurrelsColors.Background.copy(alpha = 0.72f),
                            unfocusedContainerColor = NurrelsColors.Background.copy(alpha = 0.62f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonActionButton(
                            text = "SUBMIT",
                            enabled = typedGuess.isNotBlank(),
                            onClick = {
                                viewModel.submitBlitzGuess(typedGuess)
                                typedGuess = ""
                            },
                            gradient = listOf(NurrelsColors.Cyan, Color(0xFF00B4D8)),
                            height = 52.dp,
                            modifier = Modifier.weight(2f)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                                .clickable {
                                    typedGuess = ""
                                    viewModel.skipBlitzPhrase()
                                },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SKIP", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.width(3.dp))
                            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    state.lastGuessFeedback?.let { msg ->
                        Spacer(Modifier.height(6.dp))
                        Text(msg, color = NurrelsColors.Coral, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun BlitzSummaryScreen(
    state: GameUiState,
    viewModel: GameViewModel
) {
    val mascotBob = rememberInfiniteTransition(label = "blitzMascotBob")
    val mascotScale by mascotBob.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "blitzMascotScale"
    )

    NeonBackground(accentColor = Color(0xFFFF6B35), secondaryAccent = NurrelsColors.Gold) {
        ConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))

                Box(contentAlignment = Alignment.Center) {
                    SpriteSheetAnimation(
                        drawableRes = R.drawable.sprite_correct,
                        columns = 4,
                        rows = 4,
                        fps = 10,
                        loop = true,
                        modifier = Modifier.size(160.dp)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.mascot_plain),
                        contentDescription = "Blitz Mascot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(130.dp)
                            .aspectRatio(418f / 282f)
                            .graphicsLayer {
                                scaleX = mascotScale
                                scaleY = mascotScale
                            }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (state.isNewBlitzRecord) Icons.Rounded.LocalFireDepartment else Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = NurrelsColors.Gold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (state.isNewBlitzRecord) "NEW BLITZ RECORD!" else "TIME'S UP!",
                        color = NurrelsColors.Gold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                }

                Text(
                    text = "${state.blitzScore} SOLVED",
                    color = Color.White,
                    fontSize = 46.sp,
                    fontFamily = SlurDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Text(
                    text = "Skipped: ${state.blitzSkipped} • All-Time Best: ${state.blitzBestScore}",
                    color = NurrelsColors.Cyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                if (state.roundHistory.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "BLITZ RECAP",
                        color = NurrelsColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.roundHistory.forEachIndexed { idx, rec ->
                            RoundHistoryRow(
                                index = idx,
                                record = rec,
                                playingTag = state.playingTag,
                                onPlayRaw = { viewModel.playSavedClip(rec.rawFile, "hist_raw_$idx") },
                                onPlayFlipped = { viewModel.playSavedClip(rec.flippedFile, "hist_flip_$idx") }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NeonActionButton(
                    text = "PLAY AGAIN",
                    onClick = { viewModel.startBlitzMatch() },
                    gradient = listOf(Color(0xFFFF6B35), NurrelsColors.Gold),
                    textColor = Color(0xFF1A0A00),
                    leadingContent = {
                        Icon(Icons.Rounded.Bolt, null, tint = Color(0xFF1A0A00), modifier = Modifier.size(22.dp))
                    }
                )
                TextButton(onClick = { viewModel.goHome() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Home", color = NurrelsColors.TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
