package com.nurrels.game.audio

import kotlin.math.max
import kotlin.math.min

data class MatchResult(
    val isMatch: Boolean,
    val confidence: Float,
    val bestCandidate: String
)

/**
 * Smart fuzzy speech-guess matcher for noisy party rooms.
 * Handles punctuation, case, common speech-recognition substitutions ("and" vs "&"),
 * minor misspellings (Levenshtein ratio), and phonetic similarity.
 */
object PhraseMatcher {

    fun matchGuess(targetPhrase: String, candidates: List<String>): MatchResult {
        val cleanTarget = normalize(targetPhrase)
        if (cleanTarget.isEmpty() || candidates.isEmpty()) {
            return MatchResult(false, 0f, candidates.firstOrNull().orEmpty())
        }

        var bestScore = 0f
        var bestCandidate = candidates.first()

        for (rawCandidate in candidates) {
            val cleanCand = normalize(rawCandidate)
            if (cleanCand.isEmpty()) continue

            val score = computeSimilarity(cleanTarget, cleanCand)
            if (score > bestScore) {
                bestScore = score
                bestCandidate = rawCandidate
            }
        }

        val threshold = when {
            cleanTarget.length <= 5 -> 0.80f
            cleanTarget.length <= 10 -> 0.76f
            else -> 0.74f
        }

        return MatchResult(
            isMatch = bestScore >= threshold,
            confidence = bestScore,
            bestCandidate = bestCandidate
        )
    }

    fun normalize(text: String): String {
        return text
            .lowercase()
            .replace("&", " and ")
            .replace("'", "")
            .replace("-", " ")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun computeSimilarity(target: String, guess: String): Float {
        if (target == guess) return 1.0f

        // Direct substring containment if lengths are close (e.g., "its aston villa" -> "aston villa")
        if (guess.contains(target) && guess.length <= target.length + 10) {
            return 0.96f
        }

        // Character-level normalized Levenshtein
        val charSim = levenshteinSimilarity(target, guess)

        // Compare without spaces too ("icecream" vs "ice cream")
        val noSpaceSim = levenshteinSimilarity(
            target.replace(" ", ""),
            guess.replace(" ", "")
        )

        // Phonetic simplified skeleton (reduces double letters & soft vowels)
        val phoneticSim = levenshteinSimilarity(phoneticKey(target), phoneticKey(guess))

        // Word-level best match average
        val targetWords = target.split(" ").filter { it.isNotEmpty() }
        val guessWords = guess.split(" ").filter { it.isNotEmpty() }
        val wordSim = if (targetWords.isNotEmpty() && guessWords.isNotEmpty()) {
            val matchedSum = targetWords.sumOf { tw ->
                val bestWord = guessWords.maxOf { gw ->
                    max(
                        levenshteinSimilarity(tw, gw),
                        levenshteinSimilarity(phoneticKey(tw), phoneticKey(gw)) * 0.95f
                    )
                }
                bestWord.toDouble()
            }
            (matchedSum / max(targetWords.size, guessWords.size)).toFloat()
        } else 0f

        return maxOf(charSim, noSpaceSim * 0.98f, wordSim * 0.96f, phoneticSim * 0.90f)
    }

    private fun levenshteinSimilarity(a: String, b: String): Float {
        if (a == b) return 1f
        val maxLen = max(a.length, b.length)
        if (maxLen == 0) return 1f
        val dist = levenshteinDistance(a, b)
        return (1f - dist.toFloat() / maxLen.toFloat()).coerceIn(0f, 1f)
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        var prev = IntArray(n + 1) { it }
        var curr = IntArray(n + 1)

        for (i in 1..m) {
            curr[0] = i
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[n]
    }

    private fun phoneticKey(s: String): String {
        return s.replace("ph", "f")
            .replace("ck", "k")
            .replace("c", "k")
            .replace("q", "k")
            .replace("z", "s")
            .replace("v", "f")
            .replace(Regex("([a-z])\\1+"), "$1")
            .replace(" ", "")
    }
}
