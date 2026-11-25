package com.prabhu.sol.net

import com.prabhu.sol.data.Prefs
import org.json.JSONArray
import org.json.JSONObject

/**
 * Optional AI features (rewrite, summarise, AI fix, better Tamil translation) using
 * Google's Gemini API with the user's own free key from aistudio.google.com.
 */
object Gemini {
    private const val BASE = "https://generativelanguage.googleapis.com/v1beta/models/"

    /** Tried in order when the chosen model is not available for the key. */
    private val fallbacks = listOf("gemini-3.5-flash-lite", "gemini-3.8-flash", "gemini-3.6-flash", "gemini-flash-latest", "gemini-2.5-flash")

    val suggestedModels = listOf(
        "gemini-3.5-flash-lite" to "Flash-Lite · fastest, most free uses",
        "gemini-3.8-flash" to "Flash · best quality",
    )

    suspend fun generate(prompt: String, temperature: Double = 0.6): String {
        val key = Prefs.geminiKey
        if (key.isBlank()) throw NetError("Add your free Gemini key in Settings to use AI tools.")
        val models = (listOf(Prefs.geminiModel) + fallbacks).distinct()
        var lastError: NetError? = null
        for (model in models) {
            try {
                return call(model, key, prompt, temperature)
            } catch (e: NetError) {
                lastError = e
                // Only move on to the next model when this one doesn't exist for the key.
                if (e.code != 404) throw e
            }
        }
        throw lastError ?: NetError("AI is not available right now.")
    }

    private suspend fun call(model: String, key: String, prompt: String, temperature: Double): String {
        val body = JSONObject()
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
            .put("generationConfig", JSONObject().put("temperature", temperature))
        val (code, res) = Http.post(
            BASE + model + ":generateContent",
            body.toString(),
            "application/json",
            mapOf("x-goog-api-key" to key),
        )
        if (code != 200) {
            val msg = try { JSONObject(res).optJSONObject("error")?.optString("message").orEmpty() } catch (e: Exception) { "" }
            throw when (code) {
                400, 401, 403 -> if (msg.contains("API key", true)) NetError("Your Gemini key isn't valid. Check it in Settings.", code)
                    else NetError("AI error: ${msg.ifBlank { "request refused" }}", code)
                404 -> NetError("Model \"$model\" not found.", code)
                429 -> NetError("Free AI limit reached for now. Try again in a minute (or tomorrow if the daily limit is used up).", code)
                else -> NetError("AI service error ($code). Try again.", code)
            }
        }
        val cands = JSONObject(res).optJSONArray("candidates")
        val parts = cands?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
        val sb = StringBuilder()
        if (parts != null) for (i in 0 until parts.length()) {
            val p = parts.getJSONObject(i)
            if (p.optBoolean("thought")) continue
            sb.append(p.optString("text"))
        }
        val out = sb.toString().trim().removeSurrounding("\"").trim()
        if (out.isEmpty()) throw NetError("AI gave an empty answer. Try again.")
        return out
    }

    // ---------------- Rewrite modes ----------------

    enum class Mode(val label: String, val emoji: String, val instruction: String) {
        FIX("Fix grammar", "✅", "Correct all grammar, spelling and punctuation mistakes. Keep the meaning, words and tone as close to the original as possible."),
        STANDARD("Paraphrase", "🔁", "Rewrite it in different words with the same meaning. Natural, clear English."),
        FLUENT("Fluent", "🌊", "Rewrite it so it reads smoothly and naturally, like a fluent native speaker wrote it."),
        FORMAL("Formal", "👔", "Rewrite it in a polite, professional, formal tone suitable for office communication."),
        FRIENDLY("Friendly", "😊", "Rewrite it in a warm, friendly, casual tone."),
        SIMPLE("Simple", "🧒", "Rewrite it in very simple English using short sentences and common words."),
        SHORTEN("Shorten", "✂️", "Make it much shorter while keeping the key meaning."),
        EXPAND("Expand", "➕", "Expand it with a little more detail and better flow, without inventing facts."),
        CREATIVE("Creative", "🎨", "Rewrite it in a more vivid, engaging and creative way."),
        SUMMARY("Summarise", "📝", "Summarise it in 2–4 short sentences."),
        BULLETS("Bullet points", "•", "Turn it into clear, short bullet points (use '• ' at the start of each)."),
        EMAIL("Email", "✉️", "Turn it into a clear, polite, professional email with a greeting and a sign-off. Do not add a subject line unless asked."),
        WHATSAPP("WhatsApp", "💬", "Turn it into a short, polite WhatsApp message."),
    }

    suspend fun rewrite(text: String, mode: Mode, extra: String = ""): String {
        val variant = if (Prefs.language == "en-US") "American English" else "British/Indian English"
        val prompt = buildString {
            appendLine("You are an expert English writing assistant.")
            appendLine("Task: ${mode.instruction}")
            appendLine("Use $variant spelling.")
            if (extra.isNotBlank()) appendLine("Also: $extra")
            appendLine("Reply with ONLY the final text. No explanations, no quotes, no headings.")
            appendLine()
            appendLine("Text:")
            append(text)
        }
        return generate(prompt, if (mode == Mode.FIX) 0.2 else 0.7)
    }

    /** Explains the mistakes in simple words (for learning). */
    suspend fun explain(text: String): String = generate(
        """
        You are a friendly English teacher for an Indian learner. Find the grammar mistakes in the text below.
        For each mistake write one line in this format:
        ❌ wrong part → ✅ correct part — short reason in simple English
        Then one final line starting with "✍️ Corrected:" followed by the fully corrected text.
        If there are no mistakes, reply "✅ No mistakes found." and one tip to improve style.

        Text:
        $text
        """.trimIndent(),
        0.3,
    )

    suspend fun translate(text: String, from: String, to: String): String = generate(
        """
        Translate the text below from $from to $to. Keep the meaning and tone natural, as a native speaker would say it.
        Reply with ONLY the translation.

        Text:
        $text
        """.trimIndent(),
        0.3,
    )

    suspend fun test(): String = generate("Reply with exactly: OK", 0.0)
}
