package com.prabhu.sol.net

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Google ML Kit on-device translation: free, no limits, works offline once a language is downloaded (~30 MB each). */
object Translator {

    data class Lang(val code: String, val name: String, val native: String, val speechTag: String)

    val languages = listOf(
        Lang(TranslateLanguage.ENGLISH, "English", "English", "en-IN"),
        Lang(TranslateLanguage.TAMIL, "Tamil", "தமிழ்", "ta-IN"),
        Lang(TranslateLanguage.HINDI, "Hindi", "हिन्दी", "hi-IN"),
        Lang(TranslateLanguage.TELUGU, "Telugu", "తెలుగు", "te-IN"),
        Lang(TranslateLanguage.KANNADA, "Kannada", "ಕನ್ನಡ", "kn-IN"),
        Lang(TranslateLanguage.MARATHI, "Marathi", "मराठी", "mr-IN"),
        Lang(TranslateLanguage.BENGALI, "Bengali", "বাংলা", "bn-IN"),
        Lang(TranslateLanguage.GUJARATI, "Gujarati", "ગુજરાતી", "gu-IN"),
        Lang(TranslateLanguage.URDU, "Urdu", "اردو", "ur-IN"),
        Lang(TranslateLanguage.ARABIC, "Arabic", "العربية", "ar"),
        Lang(TranslateLanguage.FRENCH, "French", "Français", "fr-FR"),
        Lang(TranslateLanguage.GERMAN, "German", "Deutsch", "de-DE"),
        Lang(TranslateLanguage.SPANISH, "Spanish", "Español", "es-ES"),
        Lang(TranslateLanguage.CHINESE, "Chinese", "中文", "zh-CN"),
        Lang(TranslateLanguage.JAPANESE, "Japanese", "日本語", "ja-JP"),
        Lang(TranslateLanguage.MALAY, "Malay", "Bahasa Melayu", "ms-MY"),
    )

    fun lang(code: String): Lang = languages.firstOrNull { it.code == code } ?: languages[0]

    suspend fun downloaded(): Set<String> = try {
        RemoteModelManager.getInstance()
            .getDownloadedModels(TranslateRemoteModel::class.java)
            .await()
            .map { it.language }
            .toSet()
    } catch (e: Exception) { emptySet() }

    /** Downloads the needed language packs (first time only), then translates. */
    suspend fun translate(text: String, from: String, to: String, wifiOnly: Boolean = false): String {
        if (from == to) return text
        val client = Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(from).setTargetLanguage(to).build()
        )
        try {
            val cond = DownloadConditions.Builder().apply { if (wifiOnly) requireWifi() }.build()
            try {
                client.downloadModelIfNeeded(cond).await()
            } catch (e: Exception) {
                throw NetError("Couldn't download the ${lang(to).name} language pack. Check your internet (needed only the first time).")
            }
            // Translate paragraph by paragraph so long texts keep their line breaks.
            val out = ArrayList<String>()
            for (line in text.split("\n")) {
                out += if (line.isBlank()) line else client.translate(line).await()
            }
            return out.joinToString("\n")
        } finally {
            client.close()
        }
    }

    suspend fun deleteModel(code: String) {
        if (code == TranslateLanguage.ENGLISH) return
        try {
            RemoteModelManager.getInstance().deleteDownloadedModel(TranslateRemoteModel.Builder(code).build()).await()
        } catch (_: Exception) {}
    }
}

suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
    addOnCanceledListener { cont.cancel() }
}
