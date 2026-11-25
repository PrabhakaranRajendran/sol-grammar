package com.prabhu.sol.ui

import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon as AndroidIcon
import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.nl.translate.TranslateLanguage
import com.prabhu.sol.ClipboardTileService
import com.prabhu.sol.R
import com.prabhu.sol.data.Prefs
import com.prabhu.sol.net.Gemini
import com.prabhu.sol.net.LanguageTool
import com.prabhu.sol.net.NetError
import com.prabhu.sol.net.Translator
import com.prabhu.sol.update.Updater
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    BackHandler { AppState.overlay = null }

    var keyField by remember { mutableStateOf(Prefs.geminiKey) }
    var showKey by remember { mutableStateOf(false) }
    var modelField by remember { mutableStateOf(Prefs.geminiModel) }
    var testMsg by remember { mutableStateOf<String?>(null) }
    var testing by remember { mutableStateOf(false) }
    var packs by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(Unit) { packs = Translator.downloaded() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { AppState.overlay = null }) { Icon(Icons.Rounded.ArrowBack, "Back") }
            Text("Settings", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        // ---------------- Checking ----------------
        SectionTitle("Grammar check")
        SCard(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            Text("English style", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
            Text("UK spelling (colour, organise) is what Indian schools and offices use.", fontSize = 12.sp, color = S.Muted)
            FlowRow(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LanguageTool.languages.forEach { (code, name) ->
                    Pill(name, selected = Prefs.language == code) { Prefs.saveLanguage(code) }
                }
            }
            ThinDivider()
            ToggleRow("Check as I type", "Checks automatically when you pause", Prefs.checkAsYouType) { Prefs.saveCheckAsYouType(it) }
            ThinDivider()
            ToggleRow("Extra suggestions (picky mode)", "Also style, wordiness and formal-writing tips", Prefs.picky) { Prefs.savePicky(it) }
        }

        // ---------------- Personal dictionary ----------------
        SectionTitle("My dictionary")
        SCard(Modifier.fillMaxWidth()) {
            Text("Words Sol should never mark as spelling mistakes (names, places, brands).", fontSize = 12.sp, color = S.Muted)
            var newWord by remember { mutableStateOf("") }
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newWord, onValueChange = { newWord = it.trim() },
                    modifier = Modifier.weight(1f), singleLine = true,
                    placeholder = { Text("e.g. Tirupur") }, shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(onClick = { if (newWord.isNotBlank()) { Prefs.addPersonalWord(newWord); newWord = "" } }) { Text("Add") }
            }
            if (Prefs.personalWords.isNotEmpty()) {
                FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Prefs.personalWords.sorted().forEach { w ->
                        Pill("$w  ✕") { Prefs.removePersonalWord(w) }
                    }
                }
            }
            if (Prefs.ignoredRules.isNotEmpty()) {
                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${Prefs.ignoredRules.size} rule(s) turned off", fontSize = 13.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { Prefs.clearIgnoredRules() }) { Text("Turn all back on") }
                }
            }
        }

        // ---------------- AI ----------------
        SectionTitle("AI (Google Gemini)")
        SCard(Modifier.fillMaxWidth()) {
            Text(
                "Free key from Google AI Studio powers AI Write, AI fix, Explain and AI translation. " +
                    "Your key stays on this phone.",
                fontSize = 12.sp, color = S.Muted,
            )
            OutlinedTextField(
                value = keyField,
                onValueChange = { keyField = it.trim() },
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                singleLine = true,
                label = { Text("Gemini API key") },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Show key")
                    }
                },
                shape = RoundedCornerShape(12.dp),
            )
            Text("Model", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
            Gemini.suggestedModels.forEach { (id, label) ->
                Row(Modifier.fillMaxWidth().clickable { modelField = id }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = modelField == id, onClick = { modelField = id })
                    Column {
                        Text(id, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(label, fontSize = 11.sp, color = S.Muted)
                    }
                }
            }
            OutlinedTextField(
                value = modelField, onValueChange = { modelField = it.trim() },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Or type another model name") }, shape = RoundedCornerShape(12.dp),
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        Prefs.saveGeminiKey(keyField)
                        Prefs.saveGeminiModel(modelField)
                        if (keyField.isBlank()) {
                            testMsg = "Key removed."
                        } else {
                            testing = true; testMsg = null
                            scope.launch {
                                testMsg = try { Gemini.test(); "✅ Saved — AI is working." } catch (e: NetError) { "⚠️ " + e.message } catch (e: Exception) { "⚠️ Couldn't test the key." }
                                testing = false
                            }
                        }
                    },
                    enabled = !testing,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = S.Purple),
                ) { Text(if (testing) "Testing…" else "Save & test") }
                OutlinedButton(onClick = { ctx.openUrl("https://aistudio.google.com/apikey") }, shape = RoundedCornerShape(12.dp)) { Text("Get free key", color = S.Purple) }
            }
            testMsg?.let { Text(it, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }
        }

        // ---------------- Use everywhere ----------------
        SectionTitle("Use Sol in other apps")
        SCard(Modifier.fillMaxWidth()) {
            Text("✍️ Select text › Check with Sol", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("In WhatsApp, Gmail, Messages… long-press to select your text, tap ⋮ (or scroll the menu) › Check with Sol › Replace.", fontSize = 12.sp, color = S.Muted)
            Spacer(Modifier.height(10.dp))
            Text("📤 Share to Sol", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("Share any text to Sol to open it in the checker.", fontSize = 12.sp, color = S.Muted)
            Spacer(Modifier.height(10.dp))
            Text("⚡ Quick Settings tile", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("Copy text anywhere, pull down the notification shade and tap \"Check copied text\".", fontSize = 12.sp, color = S.Muted)
            if (Build.VERSION.SDK_INT >= 33) {
                TextButton(onClick = {
                    val sbm = ctx.getSystemService(StatusBarManager::class.java)
                    sbm?.requestAddTileService(
                        ComponentName(ctx, ClipboardTileService::class.java),
                        "Check copied text",
                        AndroidIcon.createWithResource(ctx, R.drawable.ic_check_tile),
                        ctx.mainExecutor,
                    ) { }
                }) { Text("Add the tile") }
            } else {
                Text("Edit your Quick Settings and drag the Sol tile in.", fontSize = 12.sp, color = S.Muted)
            }
        }

        // ---------------- Translation packs ----------------
        SectionTitle("Offline translation")
        SCard(Modifier.fillMaxWidth()) {
            val list = packs.filter { it != TranslateLanguage.ENGLISH }
            if (list.isEmpty()) Text("No language packs downloaded yet. They download the first time you translate.", fontSize = 13.sp, color = S.Muted)
            list.forEach { code ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Translator.lang(code).let { "${it.name} · ${it.native}" }, modifier = Modifier.weight(1f))
                    TextButton(onClick = { scope.launch { Translator.deleteModel(code); packs = Translator.downloaded() } }) { Text("Delete", color = S.Red) }
                }
            }
        }

        // ---------------- History ----------------
        SectionTitle("History")
        SCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${Prefs.history.size} saved checks (on this phone only)", fontSize = 13.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { Prefs.clearHistory(); ctx.toast("History cleared") }, enabled = Prefs.history.isNotEmpty()) { Text("Clear", color = S.Red) }
            }
        }

        AppUpdatesSection()

        SectionTitle("About & privacy")
        SCard(Modifier.fillMaxWidth()) {
            Text("Sol ${Updater.currentVersion}", fontWeight = FontWeight.SemiBold)
            Text(
                "• Grammar check: text is sent to LanguageTool (languagetool.org) and not stored by Sol anywhere else.\n" +
                    "• AI tools: text is sent to Google Gemini with your key. Free-tier text may be used by Google to improve its products — avoid passwords or private data.\n" +
                    "• Dictionary: dictionaryapi.dev and Datamuse.\n" +
                    "• Translation: Google ML Kit, on your phone.",
                fontSize = 12.sp, color = S.Muted, lineHeight = 19.sp, modifier = Modifier.padding(top = 6.dp),
            )
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
fun HistoryScreen() {
    BackHandler { AppState.overlay = null }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { AppState.overlay = null }) { Icon(Icons.Rounded.ArrowBack, "Back") }
            Text("History", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (Prefs.history.isNotEmpty()) TextButton(onClick = { Prefs.clearHistory() }) { Text("Clear all", color = S.Red) }
        }
        if (Prefs.history.isEmpty()) {
            Text("Texts you check are saved here (on this phone only).", color = S.Muted, modifier = Modifier.padding(16.dp))
        }
        androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            items(Prefs.history.size, key = { Prefs.history[it].id }) { i ->
                val h = Prefs.history[i]
                SCard(Modifier.fillMaxWidth(), onClick = {
                    AppState.checker.setText(h.text)
                    AppState.checker.historyId = h.id
                    AppState.tab = Tab.CHECK
                    AppState.overlay = null
                }) {
                    Text(h.text, maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontSize = 14.sp)
                    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${timeAgo(h.time)} · ${h.words} words · " + if (h.issues == 0) "no issues" else "${h.issues} issue${if (h.issues == 1) "" else "s"}",
                            fontSize = 12.sp, color = if (h.issues == 0) S.Green else S.Muted, modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { Prefs.deleteHistory(h.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = S.Muted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
