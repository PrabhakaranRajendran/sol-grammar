package com.prabhu.sol.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import com.prabhu.sol.data.Prefs
import com.prabhu.sol.data.TextStats
import com.prabhu.sol.net.Gemini
import com.prabhu.sol.net.Issue
import com.prabhu.sol.net.Kind
import com.prabhu.sol.net.LanguageTool
import com.prabhu.sol.net.NetError

/**
 * One grammar-checking session: the text, the issues found, and the edits.
 * Used by the main Check screen and by the "Check with Sol" pop-up.
 */
class CheckSession(initial: String = "") {
    var value by mutableStateOf(TextFieldValue(initial, TextRange(initial.length)))
        private set
    var issues by mutableStateOf<List<Issue>>(emptyList())
        private set
    var checking by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    var lastChecked by mutableStateOf<String?>(null)
        private set
    var filter by mutableStateOf<Kind?>(null)
    var selectedKey by mutableStateOf<String?>(null)
    var historyId: Long = System.currentTimeMillis()

    // Ignored just for this text ("ruleId|flagged words").
    private val ignoredHere = HashSet<String>()

    val text: String get() = value.text
    val visibleIssues: List<Issue> get() = issues.filter { filter == null || it.kind == filter }
    val selected: Issue? get() = issues.firstOrNull { it.key == selectedKey }
    fun count(k: Kind) = issues.count { it.kind == k }
    val upToDate: Boolean get() = lastChecked == text

    /** Called on every keystroke: keeps the underlines in the right place. */
    fun onValueChange(v: TextFieldValue) {
        val old = value.text
        if (v.text != old) {
            issues = shift(old, v.text, issues)
        }
        value = v
        // Tapping inside an underlined word opens its suggestion.
        if (v.selection.collapsed) {
            val pos = v.selection.start
            val hit = issues.firstOrNull { pos >= it.offset && pos <= it.end && (filter == null || it.kind == filter) }
            if (hit != null) selectedKey = hit.key
        }
    }

    fun setText(t: String, newSession: Boolean = true) {
        value = TextFieldValue(t, TextRange(t.length))
        issues = emptyList()
        lastChecked = null
        selectedKey = null
        error = null
        ignoredHere.clear()
        if (newSession) historyId = System.currentTimeMillis()
    }

    fun clear() = setText("")

    suspend fun check(saveHistory: Boolean = true) {
        val t = text
        if (t.isBlank()) { issues = emptyList(); lastChecked = t; return }
        if (checking) return
        checking = true
        error = null
        try {
            val found = LanguageTool.check(t)
            // The user may have kept typing while we waited; only apply if text is unchanged.
            if (text == t) {
                issues = found.filter { "${it.ruleId}|${t.substring(it.offset, it.end)}" !in ignoredHere }
                lastChecked = t
                if (selectedKey != null && issues.none { it.key == selectedKey }) selectedKey = null
                if (saveHistory) {
                    val words = TextStats.wordCount(t)
                    if (words >= 3) Prefs.saveHistory(Prefs.HistoryItem(historyId, t, System.currentTimeMillis(), issues.size, words))
                }
            }
        } catch (e: NetError) {
            error = e.message
        } catch (e: Exception) {
            error = "Something went wrong. Please try again."
        } finally {
            checking = false
        }
    }

    fun apply(issue: Issue, replacement: String) {
        val t = text
        if (issue.end > t.length) return
        val newText = t.substring(0, issue.offset) + replacement + t.substring(issue.end)
        val delta = replacement.length - issue.length
        issues = issues.filter { it.key != issue.key && (it.end <= issue.offset || it.offset >= issue.end) }
            .map { if (it.offset >= issue.end) it.copy(offset = it.offset + delta) else it }
        value = TextFieldValue(newText, TextRange(issue.offset + replacement.length))
        if (lastChecked == t) lastChecked = newText
        selectedKey = nextKeyAfter(issue.offset)
    }

    /** Applies the first suggestion of every visible issue (from the end, so offsets stay valid). */
    fun fixAll(): Int {
        val list = visibleIssues.filter { it.replacements.isNotEmpty() }.sortedByDescending { it.offset }
        var t = text
        var lastStart = Int.MAX_VALUE
        var n = 0
        val applied = HashSet<String>()
        for (i in list) {
            if (i.end > lastStart || i.end > t.length) continue  // overlaps one we already changed
            t = t.substring(0, i.offset) + i.replacements[0] + t.substring(i.end)
            lastStart = i.offset
            applied += i.key
            n++
        }
        if (n == 0) return 0
        // Remaining issues are re-found by the next check.
        val wasChecked = lastChecked == text
        value = TextFieldValue(t, TextRange(t.length))
        issues = emptyList()
        selectedKey = null
        lastChecked = if (wasChecked) null else lastChecked
        return n
    }

    fun ignore(issue: Issue) {
        ignoredHere += "${issue.ruleId}|${text.substring(issue.offset, minOf(issue.end, text.length))}"
        issues = issues.filter { it.key != issue.key }
        selectedKey = nextKeyAfter(issue.offset)
    }

    fun addToDictionary(issue: Issue) {
        val word = text.substring(issue.offset, minOf(issue.end, text.length))
        Prefs.addPersonalWord(word)
        issues = issues.filter { !(it.isSpelling && text.substring(it.offset, minOf(it.end, text.length)).equals(word, true)) }
        selectedKey = nextKeyAfter(issue.offset)
    }

    fun turnOffRule(issue: Issue) {
        Prefs.ignoreRule(issue.ruleId)
        issues = issues.filter { it.ruleId != issue.ruleId }
        selectedKey = nextKeyAfter(issue.offset)
    }

    /** AI rewrite of the whole text with grammar fixed. */
    suspend fun aiFix(): Boolean {
        val t = text
        if (t.isBlank()) return false
        checking = true
        error = null
        return try {
            val fixed = Gemini.rewrite(t, Gemini.Mode.FIX)
            if (text == t) { setText(fixed, newSession = false) }
            true
        } catch (e: NetError) {
            error = e.message; false
        } catch (e: Exception) {
            error = "AI fix failed. Please try again."; false
        } finally {
            checking = false
        }
    }

    private fun nextKeyAfter(pos: Int): String? =
        visibleIssues.firstOrNull { it.offset >= pos }?.key

    companion object {
        /** Moves issues after an edit; drops the ones the edit touched. */
        fun shift(old: String, new: String, issues: List<Issue>): List<Issue> {
            if (issues.isEmpty()) return issues
            var p = 0
            val minLen = minOf(old.length, new.length)
            while (p < minLen && old[p] == new[p]) p++
            var s = 0
            while (s < minLen - p && old[old.length - 1 - s] == new[new.length - 1 - s]) s++
            val oldEnd = old.length - s
            val delta = new.length - old.length
            return issues.mapNotNull {
                when {
                    it.end < p || (it.end == p && p < oldEnd) -> it
                    it.offset >= oldEnd && it.offset > p -> it.copy(offset = it.offset + delta)
                    it.offset >= oldEnd && oldEnd == p -> it.copy(offset = it.offset + delta) // pure insert before it
                    else -> null
                }
            }
        }
    }
}

/** Underlines and highlights issues inside the text box. */
class IssueHighlighter(
    private val issues: List<Issue>,
    private val filter: Kind?,
    private val selectedKey: String?,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val out = buildAnnotatedString {
            append(text)
            for (i in issues) {
                if (filter != null && i.kind != filter) continue
                if (i.offset < 0 || i.end > text.length) continue
                val sel = i.key == selectedKey
                addStyle(
                    SpanStyle(
                        textDecoration = TextDecoration.Underline,
                        background = if (sel) S.kind(i.kind).copy(alpha = 0.28f) else S.kindLight(i.kind),
                        color = if (sel) S.Ink else Color.Unspecified,
                        fontWeight = if (sel) FontWeight.SemiBold else null,
                    ),
                    i.offset, i.end,
                )
            }
        }
        return TransformedText(out, OffsetMapping.Identity)
    }

    override fun equals(other: Any?): Boolean =
        other is IssueHighlighter && other.issues == issues && other.filter == filter && other.selectedKey == selectedKey

    override fun hashCode(): Int = issues.hashCode() * 31 + (filter?.hashCode() ?: 0) + (selectedKey?.hashCode() ?: 0)
}
