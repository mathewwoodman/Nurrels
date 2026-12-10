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
        assertEquals(14, categories.size)
        val allCats = com.nurrels.game.data.WordBank.activeCategories(includeAfterDark = true)
        assertEquals(15, allCats.size)
        val seen = mutableSetOf<String>()
        var total = 0
        for (cat in allCats) {
            assertEquals(setOf(1, 2, 3, 4), cat.phrasesByWordCount.keys)
            for ((wc, list) in cat.phrasesByWordCount) {
                assertTrue("${cat.name} ${wc}w should have >= 16 phrases", list.size >= 16)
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
        assertEquals(1748, total)
        assertEquals(8, com.nurrels.game.data.KaraokeSongbook.genres.size)
        assertTrue(com.nurrels.game.data.KaraokeSongbook.genres.all { it.songs.size == 8 })
    }

    @Test
    fun wavMixAndConcatWorkCleanly() {
        val f1 = File.createTempFile("choir_1", ".wav")
        val f2 = File.createTempFile("choir_2", ".wav")
        val mixedOut = File.createTempFile("choir_mix", ".wav")
        val concatOut = File.createTempFile("taperot_evo", ".wav")
        try {
            WavProcessor.writeWav(f1, ShortArray(1000) { 8000 }, sampleRate = 22050, channels = 1)
            WavProcessor.writeWav(f2, ShortArray(1200) { -4000 }, sampleRate = 22050, channels = 1)
            val mixed = WavProcessor.mixWavFiles(listOf(f1, f2), mixedOut)
            assertTrue(mixed != null && mixed.exists() && mixed.length() > 44)
            val concat = WavProcessor.concatWavFiles(listOf(f1, f2), concatOut, gapMs = 100)
            assertTrue(concat != null && concat.exists() && concat.length() > 44)
        } finally {
            f1.delete()
            f2.delete()
            mixedOut.delete()
            concatOut.delete()
        }
    }
}
