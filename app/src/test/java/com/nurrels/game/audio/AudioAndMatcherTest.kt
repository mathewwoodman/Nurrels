package com.nurrels.game.audio

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AudioAndMatcherTest {

    @Test
    fun wavWriteReadAndReverseRoundTrip() {
        val original = shortArrayOf(100, 200, 300, -400, -500, 600)
        val tmp = File.createTempFile("nurrels_test", ".wav")
        try {
            WavProcessor.writeWav(tmp, original, sampleRate = 22050, channels = 1)
            val parsed = WavProcessor.readWav(tmp)
            assertEquals(22050, parsed.sampleRate)
            assertEquals(1, parsed.channels)
            assertArrayEquals(original, parsed.samples)

            val rev = WavProcessor.reverseSamples(parsed.samples, channels = 1)
            assertArrayEquals(shortArrayOf(600, -500, -400, 300, 200, 100), rev)

            val revTwice = WavProcessor.reverseSamples(rev, channels = 1)
            assertArrayEquals(original, revTwice)
        } finally {
            tmp.delete()
        }
    }

    @Test
    fun stereoReversePreservesChannelOrder() {
        val stereo = shortArrayOf(10, 11, 20, 21, 30, 31)
        val rev = WavProcessor.reverseSamples(stereo, channels = 2)
        assertArrayEquals(shortArrayOf(30, 31, 20, 21, 10, 11), rev)
    }

    @Test
    fun phraseMatcherHandlesExactAndMinorSpeechTypos() {
        assertTrue(PhraseMatcher.matchGuess("Aston Villa", listOf("aston villa")).isMatch)
        assertTrue(PhraseMatcher.matchGuess("Aston Villa", listOf("Aston Vila")).isMatch)
        assertTrue(PhraseMatcher.matchGuess("Fish and Chips", listOf("fish & chips")).isMatch)
        assertTrue(PhraseMatcher.matchGuess("Jurassic Park", listOf("it's jurassic park")).isMatch)
        assertFalse(PhraseMatcher.matchGuess("Aston Villa", listOf("Manchester United")).isMatch)
        assertFalse(PhraseMatcher.matchGuess("Jurassic Park", listOf("Banana Smoothie")).isMatch)
    }

    @Test
    fun wordBankIntegrityAllCategoriesHaveOneToFourWords() {
        val categories = com.nurrels.game.data.WordBank.categories
        assertEquals(11, categories.size)
        val seen = mutableSetOf<String>()
        var total = 0
        for (cat in categories) {
            assertEquals(setOf(1, 2, 3, 4), cat.phrasesByWordCount.keys)
            for ((wc, list) in cat.phrasesByWordCount) {
                assertTrue("${cat.name} ${wc}w should have >= 25 phrases", list.size >= 25)
                for (phrase in list) {
                    assertEquals(
                        "Word count mismatch for '$phrase' in ${cat.name}",
                        wc,
                        phrase.trim().split(Regex("\\s+")).size
                    )
                    assertTrue(
                        "Duplicate phrase '$phrase'",
                        seen.add(phrase.lowercase())
                    )
                    total++
                }
            }
        }
        assertEquals(1420, total)
    }
}
