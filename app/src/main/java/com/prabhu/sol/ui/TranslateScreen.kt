package com.prabhu.sol.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.nl.translate.TranslateLanguage
import com.prabhu.sol.data.Prefs
import com.prabhu.sol.data.Speech
import com.prabhu.sol.net.Gemini
import com.prabhu.sol.net.NetError
import com.prabhu.sol.net.Translator
import kotlinx.coroutines.launch

@Composable
fun TranslateScreen() {
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var from by rememberSaveableString("tr_from", TranslateLanguage.TAMIL)
    var to by rememberSaveableString("tr_to", TranslateLanguage.ENGLISH)
    var useAi by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var downloaded by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) { downloaded = Translator.downloaded() }

    fun run() {
        val text = AppState.translateInput
        if (text.isBlank() || busy) return
        busy = true; error = null
        scope.launch {
            try {
                result = if (useAi && Prefs.hasAi) Gemini.translate(text, Translator.lang(from).name, Translator.lang(to).name)
                else Translator.translate(text, from, to)
                downloaded = Translator.downloaded()
            } catch (e: NetError) {
                error = e.message
            } catch (e: Exception) {
                error = "Translation failed: ${e.message ?: "please try again"}"
            } finally {
                busy = false
            }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        ScreenHeader("Translate", "Works offline after the first download")
        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            LangPicker(from, Modifier.weight(1f)) { from = it; result = null }
            IconButton(onClick = {
                val f = from; from = to; to = f
                result?.let { AppState.translateInput = it }
                result = null
            }) { Icon(Icons.Rounded.SwapHoriz, "Swap", tint = S.GreenDark) }
            LangPicker(to, Modifier.weight(1f)) { to = it; result = null }
        }

        Spacer(Modifier.height(12.dp))
        SCard(Modifier.fillMaxWidth()) {
            TextBox(AppState.translateInput, { AppState.translateInput = it }, "Type in ${Translator.lang(from).native}…", minHeight = 120)
            ThinDivider()
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                val voice = rememberVoiceInput(Translator.lang(from).speechTag) { AppState.translateInput = appendSpoken(AppState.translateInput, it) }
                IconButton(onClick = { clip.getText()?.text?.let { AppState.translateInput = it } }) { Icon(Icons.Rounded.ContentPaste, "Paste", tint = S.GreenDark) }
                IconButton(onClick = voice) { Icon(Icons.Rounded.Mic, "Speak in ${Translator.lang(from).name}", tint = S.GreenDark) }
                IconButton(onClick = { AppState.translateInput = ""; result = null }, enabled = AppState.translateInput.isNotEmpty()) { Icon(Icons.Rounded.DeleteOutline, "Clear", tint = S.GreenDark) }
            }
        }

        if (Prefs.hasAi) {
            ToggleRow("Use AI translation", "More natural for spoken Tamil and slang (uses your Gemini key)", useAi) { useAi = it }
        }

        Spacer(Modifier.height(8.dp))
        PrimaryButton(if (busy) "Translating…" else "Translate", Modifier.fillMaxWidth(), enabled = !busy && AppState.translateInput.isNotBlank(), icon = Icons.Rounded.Translate) { run() }
        if (busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp), color = S.Green)
            val needs = listOf(from, to).filter { it != TranslateLanguage.ENGLISH && it !in downloaded }
            if (!useAi && needs.isNotEmpty()) Text("Downloading ${needs.joinToString { Translator.lang(it).name }} language pack (one time, ~30 MB)…", fontSize = 12.sp, color = S.Muted, modifier = Modifier.padding(top = 6.dp))
        }
        error?.let { Text(it, color = S.Red, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }

        result?.let { out ->
            Spacer(Modifier.height(14.dp))
            SCard(Modifier.fillMaxWidth(), color = S.GreenLight) {
                Text(Translator.lang(to).native, fontSize = 12.sp, color = S.GreenDark, fontWeight = FontWeight.SemiBold)
                androidx.compose.foundation.text.selection.SelectionContainer {
                    Text(out, fontSize = 18.sp, lineHeight = 28.sp, modifier = Modifier.padding(top = 4.dp))
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("Copy", leading = "📋", light = S.Card) { clip.setText(AnnotatedString(out)); ctx.toast("Copied") }
                    Pill("Share", leading = "📤", light = S.Card) { ctx.shareText(out) }
                    Pill("Listen", leading = "🔊", light = S.Card) {
                        if (!Speech.speak(out, Translator.lang(to).speechTag)) ctx.toast("No ${Translator.lang(to).name} voice on this phone")
                    }
                    if (to == TranslateLanguage.ENGLISH) {
                        Pill("Check grammar", leading = "✅", light = S.Card) { AppState.openInChecker(out) }
                        Pill("Make formal", leading = "👔", light = S.Card) { AppState.openInWriter(out) }
                    }
                }
            }
        }

        SectionTitle("Good to know")
        Text(
            "• Type Tamil in Tamil script (or speak) — Sol turns it into English you can check and polish.\n" +
                "• Each language pack downloads once and then works without internet.\n" +
                "• Downloaded: " + (listOf("English") + downloaded.filter { it != TranslateLanguage.ENGLISH }.map { Translator.lang(it).name }).joinToString(),
            fontSize = 13.sp, color = S.Muted, lineHeight = 21.sp,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LangPicker(code: String, modifier: Modifier, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(S.Card).clickable { open = true }.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val l = Translator.lang(code)
            Column(Modifier.weight(1f)) {
                Text(l.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                if (l.native != l.name) Text(l.native, fontSize = 12.sp, color = S.Muted)
            }
            Icon(Icons.Rounded.ExpandMore, null, tint = S.Muted)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Translator.languages.forEach { l ->
                DropdownMenuItem(text = { Text("${l.name}  ·  ${l.native}") }, onClick = { open = false; onPick(l.code) })
            }
        }
    }
}

/** A string remembered across tab switches for this app run. */
@Composable
private fun rememberSaveableString(key: String, default: String): MutableState<String> =
    remember { TranslatePrefs.state(key, default) }

private object TranslatePrefs {
    private val map = HashMap<String, MutableState<String>>()
    fun state(key: String, default: String): MutableState<String> = map.getOrPut(key) { mutableStateOf(default) }
}
