package com.prabhu.sol.net

import org.json.JSONArray

/** Free English dictionary (dictionaryapi.dev) plus synonyms from Datamuse. No keys needed. */
object Dictionary {

    data class Sense(val definition: String, val example: String?)
    data class Meaning(val partOfSpeech: String, val senses: List<Sense>, val synonyms: List<String>, val antonyms: List<String>)
    data class Entry(
        val word: String,
        val phonetic: String?,
        val audioUrl: String?,
        val meanings: List<Meaning>,
        val synonyms: List<String>,
        val antonyms: List<String>,
        val similar: List<String>,
    )

    /** Returns null when the word is not in the dictionary. */
    suspend fun lookup(raw: String): Entry? {
        val word = raw.trim().lowercase()
        if (word.isEmpty()) return null
        val (code, res) = Http.get("https://api.dictionaryapi.dev/api/v2/entries/en/" + Http.enc(word).replace("+", "%20"))
        val syn = try { datamuse("rel_syn", word) } catch (e: Exception) { emptyList() }
        val similar = try { datamuse("ml", word) } catch (e: Exception) { emptyList() }
        val ant = try { datamuse("rel_ant", word) } catch (e: Exception) { emptyList() }

        if (code == 404) {
            if (syn.isEmpty() && similar.isEmpty()) return null
            return Entry(word, null, null, emptyList(), syn, ant, similar)
        }
        if (code != 200) throw NetError("Dictionary error ($code). Try again.", code)

        val arr = JSONArray(res)
        var phonetic: String? = null
        var audio: String? = null
        val meanings = ArrayList<Meaning>()
        val allSyn = LinkedHashSet<String>()
        val allAnt = LinkedHashSet<String>()
        for (i in 0 until arr.length()) {
            val e = arr.getJSONObject(i)
            if (phonetic == null) phonetic = e.optString("phonetic").ifBlank { null }
            e.optJSONArray("phonetics")?.let { ph ->
                for (j in 0 until ph.length()) {
                    val p = ph.getJSONObject(j)
                    if (phonetic == null) phonetic = p.optString("text").ifBlank { null }
                    val a = p.optString("audio")
                    // Prefer the UK/Indian-friendly recording when there is one.
                    if (a.isNotBlank() && (audio == null || a.contains("-uk"))) audio = a
                }
            }
            val ms = e.optJSONArray("meanings") ?: continue
            for (j in 0 until ms.length()) {
                val m = ms.getJSONObject(j)
                val defs = m.optJSONArray("definitions") ?: JSONArray()
                val senses = List(minOf(defs.length(), 5)) {
                    val d = defs.getJSONObject(it)
                    Sense(d.optString("definition"), d.optString("example").ifBlank { null })
                }
                val s = strings(m.optJSONArray("synonyms"))
                val a = strings(m.optJSONArray("antonyms"))
                allSyn += s; allAnt += a
                meanings += Meaning(m.optString("partOfSpeech"), senses, s, a)
            }
        }
        return Entry(
            word = arr.optJSONObject(0)?.optString("word") ?: word,
            phonetic = phonetic,
            audioUrl = audio,
            meanings = meanings,
            synonyms = (allSyn + syn).distinct().take(24),
            antonyms = (allAnt + ant).distinct().take(12),
            similar = similar.filter { it !in allSyn && it !in syn }.take(20),
        )
    }

    /** Spelling ideas for a word that wasn't found. */
    suspend fun suggestions(word: String): List<String> = try {
        val (code, res) = Http.get("https://api.datamuse.com/sug?max=8&s=" + Http.enc(word))
        if (code != 200) emptyList() else {
            val a = JSONArray(res)
            List(a.length()) { a.getJSONObject(it).optString("word") }.filter { !it.equals(word, true) }
        }
    } catch (e: Exception) { emptyList() }

    private suspend fun datamuse(rel: String, word: String): List<String> {
        val (code, res) = Http.get("https://api.datamuse.com/words?max=20&$rel=" + Http.enc(word))
        if (code != 200) return emptyList()
        val a = JSONArray(res)
        return List(a.length()) { a.getJSONObject(it).optString("word") }.filter { it.isNotBlank() }
    }

    private fun strings(a: JSONArray?): List<String> = if (a == null) emptyList() else List(a.length()) { a.optString(it) }
}
