package com.prabhu.sol.data

import kotlin.math.max
import kotlin.math.roundToInt

/** Word counts, reading time and a readability score, worked out on the phone. */
data class TextStats(
    val words: Int,
    val characters: Int,
    val charactersNoSpaces: Int,
    val sentences: Int,
    val paragraphs: Int,
    val avgSentenceWords: Double,
    val readingSeconds: Int,
    val speakingSeconds: Int,
    val readability: Int,
    val readabilityLabel: String,
    val longSentences: Int,
    val uniqueWords: Int,
) {
    companion object {
        private val wordRe = Regex("[A-Za-z0-9'’-]+")

        fun of(text: String): TextStats {
            val words = wordRe.findAll(text).map { it.value }.toList()
            val sentencesList = text.split(Regex("(?<=[.!?])\\s+|\\n+")).filter { s -> wordRe.containsMatchIn(s) }
            val sentences = max(sentencesList.size, if (words.isEmpty()) 0 else 1)
            val paragraphs = text.split(Regex("\\n\\s*\\n|\\n")).count { it.isNotBlank() }
            val syllables = words.sumOf { syllables(it) }
            val wc = words.size
            val flesch = if (wc == 0) 0.0 else
                206.835 - 1.015 * (wc.toDouble() / sentences) - 84.6 * (syllables.toDouble() / wc)
            val score = flesch.roundToInt().coerceIn(0, 100)
            val label = when {
                wc == 0 -> "—"
                score >= 80 -> "Very easy to read"
                score >= 65 -> "Easy to read"
                score >= 50 -> "Fairly easy"
                score >= 35 -> "A bit difficult"
                else -> "Difficult — try shorter sentences"
            }
            return TextStats(
                words = wc,
                characters = text.length,
                charactersNoSpaces = text.count { !it.isWhitespace() },
                sentences = sentences,
                paragraphs = paragraphs,
                avgSentenceWords = if (sentences == 0) 0.0 else wc.toDouble() / sentences,
                readingSeconds = (wc * 60.0 / 238).roundToInt(),
                speakingSeconds = (wc * 60.0 / 140).roundToInt(),
                readability = score,
                readabilityLabel = label,
                longSentences = sentencesList.count { s -> wordRe.findAll(s).count() > 25 },
                uniqueWords = words.map { it.lowercase() }.toSet().size,
            )
        }

        fun wordCount(text: String): Int = wordRe.findAll(text).count()

        private fun syllables(w: String): Int {
            val word = w.lowercase().filter { it in 'a'..'z' }
            if (word.isEmpty()) return 0
            if (word.length <= 3) return 1
            val trimmed = word.replace(Regex("(?:[^laeiouy]es|ed|[^laeiouy]e)$"), "").replace(Regex("^y"), "")
            return max(1, Regex("[aeiouy]{1,2}").findAll(trimmed).count())
        }

        fun duration(seconds: Int): String = when {
            seconds < 60 -> "${max(seconds, 1)} sec"
            else -> "${seconds / 60} min ${seconds % 60} sec"
        }

        /** 0–100 writing score: fewer issues per word = higher. */
        fun score(words: Int, issues: Int): Int {
            if (words == 0) return 0
            val density = issues.toDouble() / words
            return (100 * (1 - (density * 2.5).coerceAtMost(1.0))).roundToInt().coerceIn(0, 100)
        }
    }
}
