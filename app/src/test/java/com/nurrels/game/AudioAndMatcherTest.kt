package com.nurrels.game

import com.nurrels.game.audio.PhraseMatcher
import com.nurrels.game.audio.WavProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioAndMatcherTest {

    @Test
    fun reversedSamplesProduceAsymmetricDistinctWaveform() {
        val sampleCount = 3400
        // Asymmetric envelope: loud start decaying into silence
        val samples = ShortArray(sampleCount) { idx ->
            val t = idx.toFloat() / sampleCount
            val amp = ((1f - t) * (1f - t) * 24000f).toInt()
            if (idx % 2 == 0) amp.toShort() else (-amp).toShort()
        }
        val reversed = WavProcessor.reverseSamples(samples, channels = 1)
        val forwardBars = WavProcessor.computeWaveformBars(samples, barCount = 34)
        val reversedBars = WavProcessor.computeWaveformBars(reversed, barCount = 34)

        assertEquals(34, forwardBars.size)
        assertEquals(34, reversedBars.size)
        // Forward starts loud and decays; reversed starts quiet and grows
        assertTrue(forwardBars.first() > forwardBars.last() * 2f)
        assertTrue(reversedBars.last() > reversedBars.first() * 2f)
        assertNotEquals(forwardBars, reversedBars)
    }

    @Test
    fun phraseMatcherHandlesExactAndFuzzyPartyGuesses() {
        assertTrue(PhraseMatcher.matchGuess("The Palace of Versailles", listOf("the palace of versailles")).isMatch)
        assertTrue(PhraseMatcher.matchGuess("Aston Villa", listOf("aston vila")).isMatch)
        assertFalse(PhraseMatcher.matchGuess("Aston Villa", listOf("banana split")).isMatch)
    }
}
