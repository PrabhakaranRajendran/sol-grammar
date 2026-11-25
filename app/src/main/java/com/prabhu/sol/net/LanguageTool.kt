package com.prabhu.sol.net

import com.prabhu.sol.data.Prefs
import org.json.JSONObject

/** The three groups shown as tabs, like Grammarly. */
enum class Kind(val label: String) { CORRECTNESS("Correctness"), CLARITY("Clarity"), ENGAGEMENT("Engagement") }

data class Issue(
    val offset: Int,
    val length: Int,
    val title: String,
    val message: String,
    val replacements: List<String>,
    val ruleId: String,
    val categoryId: String,
    val issueType: String,
    val kind: Kind,
) {
    val end: Int get() = offset + length
    val key: String get() = "$ruleId@$offset:$length"
    val isSpelling: Boolean get() = issueType == "misspelling" || categoryId == "TYPOS"
}

/**
 * Free grammar checking through the public LanguageTool API (no key needed).
 * Limits: about 20 checks a minute and 20 KB of text per check.
 */
object LanguageTool {
    const val MAX_CHARS = 12_000
    private const val URL = "https://api.languagetool.org/v2/check"

    val languages = listOf(
        "en-GB" to "English (UK / India)",
        "en-US" to "English (US)",
        "en-AU" to "English (Australia)",
        "en-CA" to "English (Canada)",
        "en-NZ" to "English (New Zealand)",
        "en-ZA" to "English (South Africa)",
    )

    suspend fun check(text: String): List<Issue> {
        if (text.isBlank()) return emptyList()
        val body = buildList {
            add("text" to text.take(MAX_CHARS))
            add("language" to Prefs.language)
            if (Prefs.picky) add("level" to "picky")
        }
        val (code, res) = Http.post(URL, Http.form(*body.toTypedArray()), "application/x-www-form-urlencoded")
        when (code) {
            200 -> {}
            429 -> throw NetError("Too many checks in one minute. Wait a few seconds and try again.", code)
            413 -> throw NetError("This text is too long to check in one go. Try a shorter part.", code)
            else -> throw NetError("Grammar service error ($code). Please try again.", code)
        }
        val matches = JSONObject(res).optJSONArray("matches") ?: return emptyList()
        val out = ArrayList<Issue>()
        for (i in 0 until matches.length()) {
            val m = matches.getJSONObject(i)
            val rule = m.optJSONObject("rule") ?: JSONObject()
            val cat = rule.optJSONObject("category") ?: JSONObject()
            val ruleId = rule.optString("id")
            val catId = cat.optString("id")
            val issueType = rule.optString("issueType")
            val offset = m.optInt("offset")
            val length = m.optInt("length")
            if (length <= 0 || offset + length > text.length) continue

            val flagged = text.substring(offset, offset + length)
            if (ruleId in Prefs.ignoredRules) continue
            if ((issueType == "misspelling" || catId == "TYPOS") &&
                Prefs.personalWords.any { it.equals(flagged, ignoreCase = true) }
            ) continue

            val reps = m.optJSONArray("replacements")
            val replacements = if (reps == null) emptyList() else
                List(minOf(reps.length(), 6)) { reps.getJSONObject(it).optString("value") }.filter { it != flagged }

            out += Issue(
                offset = offset,
                length = length,
                title = titleFor(catId, issueType, m.optString("shortMessage"), cat.optString("name")),
                message = m.optString("message").replace("‘", "\"").replace("’", "\""),
                replacements = replacements,
                ruleId = ruleId,
                categoryId = catId,
                issueType = issueType,
                kind = kindOf(catId, issueType),
            )
        }
        return out.sortedBy { it.offset }
    }

    private val clarityCats = setOf("REDUNDANCY", "PLAIN_ENGLISH", "STYLE", "WORDINESS", "SEMANTICS")
    private val engagementCats = setOf("REPETITIONS_STYLE", "CREATIVE_WRITING", "TEXT_ANALYSIS", "GENDER_NEUTRALITY")

    private fun kindOf(cat: String, issueType: String): Kind = when {
        cat in engagementCats -> Kind.ENGAGEMENT
        cat in clarityCats -> Kind.CLARITY
        issueType == "style" || issueType == "register" || issueType == "locale-violation" -> Kind.CLARITY
        else -> Kind.CORRECTNESS
    }

    private fun titleFor(cat: String, issueType: String, short: String, catName: String): String {
        val byCat = when (cat) {
            "TYPOS" -> "Spelling"
            "GRAMMAR" -> "Grammar"
            "PUNCTUATION" -> "Punctuation"
            "CASING" -> "Capital letter"
            "CONFUSED_WORDS" -> "Wrong word"
            "TYPOGRAPHY" -> "Spacing or symbol"
            "COLLOCATIONS" -> "Word choice"
            "COMPOUNDING" -> "Joined or hyphenated word"
            "REDUNDANCY" -> "Wordy"
            "PLAIN_ENGLISH" -> "Simpler word"
            "STYLE" -> "Style"
            "REPETITIONS_STYLE" -> "Repeated word"
            "CREATIVE_WRITING" -> "Make it lively"
            "SEMANTICS" -> "Check the meaning"
            "AMERICAN_ENGLISH_STYLE", "BRITISH_ENGLISH" -> "Spelling style"
            else -> null
        }
        if (issueType == "misspelling") return "Spelling"
        return byCat ?: short.ifBlank { catName.ifBlank { "Suggestion" } }
    }
}
