package com.prabhu.sol.ui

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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prabhu.sol.data.Prefs
import com.prabhu.sol.data.Speech
import com.prabhu.sol.data.TextStats
import com.prabhu.sol.net.Gemini
import com.prabhu.sol.net.NetError
import kotlinx.coroutines.launch

/** AI paraphraser / tone changer, like QuillBot. */
@Composable
fun WriteScreen() {
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf(Gemini.Mode.STANDARD) }
    var extra by remember { mutableStateOf("") }
    var showExtra by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun run() {
        if (AppState.writeInput.isBlank() || busy) return
        busy = true; error = null
        scope.launch {
            try {
                result = Gemini.rewrite(AppState.writeInput, mode, extra)
            } catch (e: NetError) {
                error = e.message
            } catch (e: Exception) {
                error = "Something went wrong. Try again."
            } finally {
                busy = false
            }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        ScreenHeader("AI Write", "Paraphrase, change tone, shorten, summarise") {
            RoundIcon(Icons.Rounded.Settings, "Settings") { AppState.overlay = Overlay.SETTINGS }
        }

        if (!Prefs.hasAi) {
            Spacer(Modifier.height(8.dp))
            AiSetupCard()
        }

        SectionTitle("Mode")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Gemini.Mode.entries.forEach { m ->
                Pill(m.label, selected = m == mode, color = S.Purple, light = S.PurpleLight, leading = m.emoji) { mode = m }
            }
        }

        Spacer(Modifier.height(14.dp))
        SCard(Modifier.fillMaxWidth()) {
            TextBox(AppState.writeInput, { AppState.writeInput = it }, "Type or paste text to rewrite…", minHeight = 150)
            ThinDivider()
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${TextStats.wordCount(AppState.writeInput)} words", fontSize = 12.sp, color = S.Muted, modifier = Modifier.weight(1f))
                val voice = rememberVoiceInput { AppState.writeInput = appendSpoken(AppState.writeInput, it) }
                IconButton(onClick = { clip.getText()?.text?.let { AppState.writeInput = it } }) { Icon(Icons.Rounded.ContentPaste, "Paste", tint = S.GreenDark) }
                IconButton(onClick = voice) { Icon(Icons.Rounded.Mic, "Voice", tint = S.GreenDark) }
                IconButton(onClick = { AppState.writeInput = ""; result = null }, enabled = AppState.writeInput.isNotEmpty()) { Icon(Icons.Rounded.DeleteOutline, "Clear", tint = S.GreenDark) }
            }
        }

        TextButton(onClick = { showExtra = !showExtra }) {
            Text(if (showExtra) "− Hide extra instruction" else "+ Add an instruction (e.g. \"mention delivery by Friday\")", color = S.Purple, fontSize = 13.sp)
        }
        if (showExtra) {
            OutlinedTextField(
                value = extra, onValueChange = { extra = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Extra instruction (optional)") },
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(8.dp))
        }

        PrimaryButton(
            if (busy) "Writing…" else "${mode.emoji}  ${mode.label}",
            Modifier.fillMaxWidth(),
            enabled = !busy && AppState.writeInput.isNotBlank() && Prefs.hasAi,
            color = S.Purple,
        ) { run() }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp), color = S.Purple)
        error?.let { Text(it, color = S.Red, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }

        result?.let { out ->
            SectionTitle("Result")
            SCard(Modifier.fillMaxWidth(), color = S.PurpleLight) {
                androidx.compose.foundation.text.selection.SelectionContainer {
                    Text(out, fontSize = 16.sp, lineHeight = 26.sp)
                }
                Text("${TextStats.wordCount(out)} words", fontSize = 12.sp, color = S.Muted, modifier = Modifier.padding(top = 8.dp))
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("Copy", leading = "📋") { clip.setText(AnnotatedString(out)); ctx.toast("Copied") }
                    Pill("Share", leading = "📤") { ctx.shareText(out) }
                    Pill("Try again", leading = "🔄") { run() }
                    Pill("Use this", leading = "⬆️") { AppState.writeInput = out; result = null }
                    Pill("Check grammar", leading = "✅") { AppState.openInChecker(out) }
                    Pill("Listen", leading = "🔊") { Speech.speak(out) }
                }
            }
        }

        SectionTitle("Tips")
        Text(
            "• Formal is great for emails to HR, clients and banks.\n" +
                "• WhatsApp mode makes short, polite customer replies.\n" +
                "• Free Gemini keys have a daily limit — Flash-Lite gives the most uses.",
            fontSize = 13.sp, color = S.Muted, lineHeight = 21.sp,
        )
        Spacer(Modifier.height(24.dp))
    }
}
