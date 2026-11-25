package com.prabhu.sol.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

/** Settings and small saved lists, kept in SharedPreferences. */
object Prefs {
    private lateinit var sp: SharedPreferences

    fun init(context: Context) {
        sp = context.getSharedPreferences("sol", Context.MODE_PRIVATE)
        language = sp.getString("language", "en-GB") ?: "en-GB"
        picky = sp.getBoolean("picky", true)
        checkAsYouType = sp.getBoolean("checkAsYouType", true)
        geminiKey = sp.getString("geminiKey", "") ?: ""
        geminiModel = sp.getString("geminiModel", DEFAULT_MODEL) ?: DEFAULT_MODEL
        personalWords = sp.getStringSet("personalWords", emptySet())?.toSet() ?: emptySet()
        ignoredRules = sp.getStringSet("ignoredRules", emptySet())?.toSet() ?: emptySet()
    }

    const val DEFAULT_MODEL = "gemini-3.5-flash-lite"

    // ---- Observable settings (Compose re-draws when they change) ----
    var language by mutableStateOf("en-GB")
        private set
    var picky by mutableStateOf(true)
        private set
    var checkAsYouType by mutableStateOf(true)
        private set
    var geminiKey by mutableStateOf("")
        private set
    var geminiModel by mutableStateOf(DEFAULT_MODEL)
        private set
    var personalWords by mutableStateOf<Set<String>>(emptySet())
        private set
    var ignoredRules by mutableStateOf<Set<String>>(emptySet())
        private set

    fun saveLanguage(v: String) { language = v; sp.edit().putString("language", v).apply() }
    fun savePicky(v: Boolean) { picky = v; sp.edit().putBoolean("picky", v).apply() }
    fun saveCheckAsYouType(v: Boolean) { checkAsYouType = v; sp.edit().putBoolean("checkAsYouType", v).apply() }
    fun saveGeminiKey(v: String) { geminiKey = v.trim(); sp.edit().putString("geminiKey", geminiKey).apply() }
    fun saveGeminiModel(v: String) {
        geminiModel = v.trim().ifBlank { DEFAULT_MODEL }
        sp.edit().putString("geminiModel", geminiModel).apply()
    }

    val hasAi: Boolean get() = geminiKey.isNotBlank()

    fun addPersonalWord(w: String) {
        personalWords = personalWords + w.trim()
        sp.edit().putStringSet("personalWords", personalWords).apply()
    }
    fun removePersonalWord(w: String) {
        personalWords = personalWords - w
        sp.edit().putStringSet("personalWords", personalWords).apply()
    }
    fun ignoreRule(id: String) {
        ignoredRules = ignoredRules + id
        sp.edit().putStringSet("ignoredRules", ignoredRules).apply()
    }
    fun clearIgnoredRules() {
        ignoredRules = emptySet()
        sp.edit().putStringSet("ignoredRules", ignoredRules).apply()
    }

    // ---- Updates ----
    var autoUpdateCheck: Boolean
        get() = sp.getBoolean("autoUpdateCheck", true)
        set(v) = sp.edit().putBoolean("autoUpdateCheck", v).apply()
    var lastUpdateCheck: Long
        get() = sp.getLong("lastUpdateCheck", 0L)
        set(v) = sp.edit().putLong("lastUpdateCheck", v).apply()

    // ---- Learn ----
    var quizBest: Int
        get() = sp.getInt("quizBest", 0)
        set(v) = sp.edit().putInt("quizBest", v).apply()
    var quizStreak: Int
        get() = sp.getInt("quizStreak", 0)
        set(v) = sp.edit().putInt("quizStreak", v).apply()
    var quizLastDay: Long
        get() = sp.getLong("quizLastDay", 0L)
        set(v) = sp.edit().putLong("quizLastDay", v).apply()

    // ---- Word search history ----
    var recentWords: List<String>
        get() = readList("recentWords")
        set(v) = writeList("recentWords", v.take(15))

    var favouriteWords: List<String>
        get() = readList("favouriteWords")
        set(v) = writeList("favouriteWords", v)

    // ---- Last text in the checker (restored when the app opens again) ----
    var draft: String
        get() = sp.getString("draft", "") ?: ""
        set(v) = sp.edit().putString("draft", v).apply()

    private fun readList(key: String): List<String> = try {
        val a = JSONArray(sp.getString(key, "[]"))
        List(a.length()) { a.getString(it) }
    } catch (e: Exception) { emptyList() }

    private fun writeList(key: String, v: List<String>) {
        sp.edit().putString(key, JSONArray(v).toString()).apply()
    }

    // ---- History of checked texts ----
    data class HistoryItem(val id: Long, val text: String, val time: Long, val issues: Int, val words: Int)

    var history by mutableStateOf<List<HistoryItem>>(emptyList())
        private set

    fun loadHistory() {
        history = try {
            val a = JSONArray(sp.getString("history", "[]"))
            List(a.length()) {
                val o = a.getJSONObject(it)
                HistoryItem(o.getLong("id"), o.getString("text"), o.getLong("time"), o.optInt("issues"), o.optInt("words"))
            }
        } catch (e: Exception) { emptyList() }
    }

    /** Saves (or updates) one entry; keeps the newest 60. */
    fun saveHistory(item: HistoryItem) {
        val list = (listOf(item) + history.filter { it.id != item.id }).take(60)
        history = list
        persistHistory()
    }

    fun deleteHistory(id: Long) { history = history.filter { it.id != id }; persistHistory() }
    fun clearHistory() { history = emptyList(); persistHistory() }

    private fun persistHistory() {
        val a = JSONArray()
        history.forEach {
            a.put(JSONObject().put("id", it.id).put("text", it.text).put("time", it.time).put("issues", it.issues).put("words", it.words))
        }
        sp.edit().putString("history", a.toString()).apply()
    }
}
