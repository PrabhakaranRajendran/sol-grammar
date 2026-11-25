package com.prabhu.sol.data

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** Read aloud (Android text-to-speech) and pronunciation audio. */
object Speech {
    private var tts: TextToSpeech? = null
    private var ready = false
    var speaking by mutableStateOf(false)
        private set

    fun init(context: Context) {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status -> ready = status == TextToSpeech.SUCCESS }
        tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { speaking = true }
            override fun onDone(utteranceId: String?) { speaking = false }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { speaking = false }
        })
    }

    /** [tag] like "en-IN" or "ta-IN". Returns false when the phone has no voice for it. */
    fun speak(text: String, tag: String = "en-IN"): Boolean {
        val t = tts ?: return false
        if (!ready || text.isBlank()) return false
        val loc = Locale.forLanguageTag(tag)
        val ok = t.setLanguage(loc)
        if (ok == TextToSpeech.LANG_MISSING_DATA || ok == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (!tag.startsWith("en")) return false
            t.setLanguage(Locale.UK)
        }
        t.setSpeechRate(0.95f)
        t.speak(text.take(TextToSpeech.getMaxSpeechInputLength() - 1), TextToSpeech.QUEUE_FLUSH, null, "sol")
        speaking = true
        return true
    }

    fun stop() { tts?.stop(); speaking = false }

    private var player: MediaPlayer? = null

    fun playUrl(url: String, onFail: () -> Unit) {
        try {
            player?.release()
            player = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
                setDataSource(url)
                setOnPreparedListener { it.start() }
                setOnErrorListener { _, _, _ -> onFail(); true }
                setOnCompletionListener { it.release(); if (player === it) player = null }
                prepareAsync()
            }
        } catch (e: Exception) {
            onFail()
        }
    }

    /** Intent for Google voice typing. */
    fun voiceIntent(tag: String = "en-IN", prompt: String = "Speak now"): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag)
            .putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
}
