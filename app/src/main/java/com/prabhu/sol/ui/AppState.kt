package com.prabhu.sol.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.prabhu.sol.data.Prefs

enum class Tab(val label: String) { CHECK("Check"), WRITE("AI Write"), WORDS("Words"), TRANSLATE("Translate"), LEARN("Learn") }
enum class Overlay { SETTINGS, HISTORY }

/** App-wide UI state that should survive switching tabs. */
object AppState {
    var tab by mutableStateOf(Tab.CHECK)
    var overlay by mutableStateOf<Overlay?>(null)

    val checker: CheckSession by lazy { CheckSession(Prefs.draft) }

    var writeInput by mutableStateOf("")
    var wordQuery by mutableStateOf("")
    var translateInput by mutableStateOf("")

    /** Opens the checker with [text] (from share / clipboard / history). */
    fun openInChecker(text: String) {
        checker.setText(text)
        tab = Tab.CHECK
        overlay = null
    }

    fun openInWriter(text: String) {
        writeInput = text
        tab = Tab.WRITE
        overlay = null
    }

    fun openInTranslator(text: String) {
        translateInput = text
        tab = Tab.TRANSLATE
        overlay = null
    }

    fun lookUp(word: String) {
        wordQuery = word
        tab = Tab.WORDS
        overlay = null
    }
}

fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

fun Context.shareText(text: String) {
    if (text.isBlank()) return
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, "Share text").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        toast("No browser found")
    }
}
