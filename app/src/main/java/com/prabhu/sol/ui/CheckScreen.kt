package com.prabhu.sol.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prabhu.sol.data.Prefs
import com.prabhu.sol.data.Speech
import com.prabhu.sol.data.TextStats
import com.prabhu.sol.net.Gemini
import com.prabhu.sol.net.Kind
import com.prabhu.sol.net.LanguageTool
import com.prabhu.sol.net.NetError
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CheckScreen() {
    val s = AppState.checker
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var showStats by remember { mutableStateOf(false) }
    var explain by remember { mutableStateOf<String?>(null) }
    var explaining by remember { mutableStateOf(false) }
    var langMenu by remember { mutableStateOf(false) }

    // Check as you type: wait until typing pauses, then check.
    LaunchedEffect(s.text, Prefs.checkAsYouType, Prefs.language, Prefs.picky) {
        Prefs.draft = s.text
        if (Prefs.checkAsYouType && s.text.isNotBlank() && !s.upToDate) {
            delay(1600)
            s.check()
        }
    }
    // Settings changed → results must be refreshed.
    LaunchedEffect(Prefs.language, Prefs.picky, Prefs.personalWords, Prefs.ignoredRules) {
        if (s.lastChecked != null && s.text.isNotBlank()) { delay(300); s.check(saveHistory = false) }
    }

    val words = remember(s.text) { TextStats.wordCount(s.text) }
    val voice = rememberVoiceInput { spoken ->
        val t = appendSpoken(s.text, spoken)
        s.onValueChange(TextFieldValue(t, TextRange(t.length)))
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        // ---------- Header ----------
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(S.Green), contentAlignment = Alignment.Center) {
                Text("S", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("Sol", fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 24.sp)
                Box {
                    Text(
                        (LanguageTool.languages.firstOrNull { it.first == Prefs.language }?.second ?: Prefs.language) + " ▾",
                        fontSize = 12.sp, color = S.Muted,
                        modifier = Modifier.clickable { langMenu = true },
                    )
                    DropdownMenu(expanded = langMenu, onDismissRequest = { langMenu = false }) {
                        LanguageTool.languages.forEach { (code, name) ->
                            DropdownMenuItem(text = { Text(name) }, onClick = { langMenu = false; Prefs.saveLanguage(code) })
                        }
                    }
                }
            }
            RoundIcon(Icons.Rounded.History, "History") { AppState.overlay = Overlay.HISTORY }
            Spacer(Modifier.width(8.dp))
            RoundIcon(Icons.Rounded.Settings, "Settings") { AppState.overlay = Overlay.SETTINGS }
        }

        // ---------- Score + category tabs ----------
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ScoreRing(if (s.lastChecked == null || words == 0) null else TextStats.score(words, s.issues.size))
            Spacer(Modifier.width(12.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KindTab("All", s.issues.size, S.Green, s.filter == null, Modifier.weight(1f)) { s.filter = null }
                Kind.entries.forEach { k ->
                    KindTab(k.label.take(if (k == Kind.ENGAGEMENT) 6 else 7).let { if (it.length < k.label.length) "$it." else it }, s.count(k), S.kind(k), s.filter == k, Modifier.weight(1.2f)) {
                        s.filter = if (s.filter == k) null else k
                    }
                }
            }
        }

        // ---------- Editor ----------
        Spacer(Modifier.height(12.dp))
        SCard(Modifier.fillMaxWidth(), padding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)) {
            Box(Modifier.fillMaxWidth().heightIn(min = 190.dp)) {
                if (s.text.isEmpty()) Text(
                    "Type, paste or speak your text…\n\nTip: select text in any app and tap \"Check with Sol\".",
                    color = S.Muted, fontSize = 16.sp, lineHeight = 26.sp,
                )
                BasicTextField(
                    value = s.value,
                    onValueChange = { if (it.text.length <= LanguageTool.MAX_CHARS) s.onValueChange(it) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 190.dp),
                    textStyle = TextStyle(fontSize = 17.sp, lineHeight = 28.sp, color = S.Ink, fontFamily = Poppins),
                    cursorBrush = SolidColor(S.Green),
                    visualTransformation = IssueHighlighter(s.issues, s.filter, s.selectedKey),
                )
            }
            ThinDivider()
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("$words words", fontSize = 12.sp, color = S.Muted, modifier = Modifier.weight(1f))
                ToolIcon(Icons.Rounded.ContentPaste, "Paste") {
                    val t = clip.getText()?.text
                    if (t.isNullOrBlank()) ctx.toast("Clipboard is empty") else s.setText(if (s.text.isBlank()) t else s.text.trimEnd() + "\n" + t, newSession = s.text.isBlank())
                }
                ToolIcon(Icons.Rounded.Mic, "Voice typing", onClick = voice)
                ToolIcon(if (Speech.speaking) Icons.Rounded.StopCircle else Icons.Rounded.VolumeUp, "Read aloud", enabled = s.text.isNotBlank()) {
                    if (Speech.speaking) Speech.stop() else if (!Speech.speak(s.text)) ctx.toast("Text-to-speech isn't ready")
                }
                ToolIcon(Icons.Rounded.ContentCopy, "Copy", enabled = s.text.isNotBlank()) { clip.setText(AnnotatedString(s.text)); ctx.toast("Copied") }
                ToolIcon(Icons.Rounded.Share, "Share", enabled = s.text.isNotBlank()) { ctx.shareText(s.text) }
                ToolIcon(Icons.Rounded.DeleteOutline, "Clear", enabled = s.text.isNotEmpty()) { s.clear() }
            }
        }

        // ---------- Status + main actions ----------
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            val status = when {
                s.checking -> "Checking…"
                s.error != null -> s.error!!
                s.text.isBlank() -> "Ready when you are"
                !s.upToDate -> if (Prefs.checkAsYouType) "Waiting for you to pause…" else "Tap Check"
                s.issues.isEmpty() -> "✅ Looks great — no issues found"
                else -> "${s.issues.size} suggestion${if (s.issues.size == 1) "" else "s"}"
            }
            if (s.checking) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = S.Green)
            Text(
                status,
                color = when { s.error != null -> S.Red; s.issues.isNotEmpty() && s.upToDate -> S.Red; else -> S.Muted },
                fontSize = 13.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).padding(start = if (s.checking) 8.dp else 4.dp),
            )
            TextButton(onClick = { showStats = !showStats }, enabled = s.text.isNotBlank()) {
                Icon(Icons.Rounded.BarChart, null, Modifier.size(18.dp), tint = S.GreenDark)
                Text(" Stats", color = S.GreenDark)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!Prefs.checkAsYouType || !s.upToDate || s.error != null) {
                PrimaryButton("Check", Modifier.weight(1f), enabled = s.text.isNotBlank() && !s.checking, icon = Icons.Rounded.Spellcheck) {
                    scope.launch { s.check() }
                }
            }
            val fixable = s.visibleIssues.count { it.replacements.isNotEmpty() }
            if (fixable > 0 && s.upToDate) {
                PrimaryButton("Fix all ($fixable)", Modifier.weight(1f), icon = Icons.Rounded.DoneAll) {
                    val n = s.fixAll()
                    ctx.toast("Fixed $n — checking again")
                    scope.launch { delay(200); s.check() }
                }
            }
        }
        if (s.text.isNotBlank()) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AiChip("AI fix", Icons.Rounded.AutoFixHigh, Modifier.weight(1f)) {
                    if (!Prefs.hasAi) {
                        ctx.toast("Add your free Gemini key first")
                        AppState.overlay = Overlay.SETTINGS
                    } else {
                        scope.launch { if (s.aiFix()) ctx.toast("Fixed with AI") }
                    }
                }
                AiChip("Explain", Icons.Rounded.School, Modifier.weight(1f)) {
                    if (!Prefs.hasAi) {
                        ctx.toast("Add your free Gemini key first")
                        AppState.overlay = Overlay.SETTINGS
                    } else {
                        explaining = true
                        scope.launch {
                            explain = try { Gemini.explain(s.text) } catch (e: NetError) { "⚠️ " + e.message } catch (e: Exception) { "⚠️ Couldn't explain right now." }
                            explaining = false
                        }
                    }
                }
                AiChip("Rewrite", Icons.Rounded.AutoAwesome, Modifier.weight(1f)) { AppState.openInWriter(s.text) }
            }
        }

        // ---------- Stats ----------
        AnimatedVisibility(showStats && s.text.isNotBlank()) {
            StatsCard(s.text, s.issues.size, s.upToDate)
        }

        // ---------- AI explanation ----------
        if (explaining || explain != null) {
            Spacer(Modifier.height(12.dp))
            SCard(Modifier.fillMaxWidth(), color = S.PurpleLight) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.School, null, tint = S.Purple)
                    Text("Teacher's notes", fontWeight = FontWeight.Bold, color = S.Purple, modifier = Modifier.weight(1f).padding(start = 8.dp))
                    if (!explaining) TextButton(onClick = { explain = null }) { Text("Close", color = S.Purple) }
                }
                if (explaining) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp), color = S.Purple)
                explain?.let { Text(it, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 6.dp)) }
            }
        }

        // ---------- Suggestions ----------
        val list = s.visibleIssues
        if (list.isNotEmpty()) {
            SectionTitle(if (s.filter == null) "Suggestions" else s.filter!!.label)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Selected one first, so tapping a word in the text shows its fix right away.
                val ordered = list.sortedBy { if (it.key == s.selectedKey) -1 else it.offset }
                ordered.forEach { issue ->
                    val flagged = s.text.substring(issue.offset.coerceAtMost(s.text.length), issue.end.coerceAtMost(s.text.length))
                    IssueCard(
                        issue = issue,
                        flagged = flagged,
                        selected = issue.key == s.selectedKey,
                        onSelect = { s.selectedKey = if (s.selectedKey == issue.key) null else issue.key },
                        onApply = { s.apply(issue, it) },
                        onIgnore = { s.ignore(issue) },
                        onAddWord = { s.addToDictionary(issue); ctx.toast("Added \"$flagged\" to your dictionary") },
                        onTurnOff = { s.turnOffRule(issue); ctx.toast("Rule turned off. Turn it back on in Settings.") },
                    )
                }
            }
        } else if (s.text.isBlank()) {
            Spacer(Modifier.height(16.dp))
            QuickStart()
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ScoreRing(score: Int?) {
    val color = when {
        score == null -> S.Line
        score >= 85 -> S.Green
        score >= 60 -> S.Amber
        else -> S.Red
    }
    Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { (score ?: 0) / 100f },
            modifier = Modifier.fillMaxSize(),
            color = color,
            trackColor = S.Line,
            strokeWidth = 5.dp,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(score?.toString() ?: "–", fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 18.sp, color = if (score == null) S.Muted else color)
            Text("score", fontSize = 9.sp, color = S.Muted, lineHeight = 10.sp)
        }
    }
}

@Composable
private fun KindTab(label: String, count: Int, color: Color, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) color.copy(alpha = 0.12f) else Color.White)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(count.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color, lineHeight = 18.sp)
        Text(label, fontSize = 10.sp, color = if (selected) color else S.Muted, maxLines = 1, lineHeight = 12.sp)
        Box(Modifier.padding(top = 3.dp).width(22.dp).height(3.dp).clip(CircleShape).background(if (selected) color else Color.Transparent))
    }
}

@Composable
private fun ToolIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(40.dp)) {
        Icon(icon, label, tint = if (enabled) S.GreenDark else S.Line, modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun AiChip(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.clip(RoundedCornerShape(12.dp)).background(S.PurpleLight).clickable(onClick = onClick).padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = S.Purple, modifier = Modifier.size(17.dp))
        Text(" $text", color = S.Purple, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun StatsCard(text: String, issues: Int, upToDate: Boolean) {
    val st = remember(text) { TextStats.of(text) }
    Column {
        Spacer(Modifier.height(12.dp))
        SCard(Modifier.fillMaxWidth()) {
            Text("Text details", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val rows = listOf(
                "Words" to st.words.toString(),
                "Characters" to "${st.characters} (${st.charactersNoSpaces} without spaces)",
                "Sentences" to st.sentences.toString(),
                "Paragraphs" to st.paragraphs.toString(),
                "Unique words" to st.uniqueWords.toString(),
                "Avg. sentence" to "%.1f words".format(st.avgSentenceWords),
                "Long sentences (25+ words)" to st.longSentences.toString(),
                "Reading time" to TextStats.duration(st.readingSeconds),
                "Speaking time" to TextStats.duration(st.speakingSeconds),
                "Readability" to "${st.readability}/100 · ${st.readabilityLabel}",
            ) + if (upToDate) listOf("Writing score" to "${TextStats.score(st.words, issues)}/100") else emptyList()
            rows.forEach { (k, v) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(k, fontSize = 13.sp, color = S.Muted, modifier = Modifier.weight(1f))
                    Text(v, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun QuickStart() {
    val samples = listOf(
        "I need one advice regarding the order. Kindly do the needful and revert back.",
        "He don't know where is the shop. We reached to Tirupur yesterday night.",
        "Myself Prabhu. I am having 7 years experience in HRIS and i am knowing SuccessFactors very good.",
    )
    SCard(Modifier.fillMaxWidth(), color = S.GreenLight) {
        Text("Try an example", fontWeight = FontWeight.Bold, color = S.GreenDark)
        Text("Tap one to load it and see Sol at work.", fontSize = 12.sp, color = S.GreenDark)
        samples.forEach {
            Text(
                "“$it”",
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 10.dp).clip(RoundedCornerShape(10.dp)).background(Color.White)
                    .clickable { AppState.checker.setText(it) }.padding(12.dp).fillMaxWidth(),
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    SCard(Modifier.fillMaxWidth()) {
        Text("Use Sol in every app", fontWeight = FontWeight.Bold)
        Text(
            "• Select text in WhatsApp, Gmail etc. › ⋮ › Check with Sol › Replace\n" +
                "• Share any text to Sol\n" +
                "• Add the \"Check copied text\" tile to Quick Settings",
            fontSize = 13.sp, color = S.Muted, lineHeight = 21.sp, modifier = Modifier.padding(top = 6.dp),
        )
    }
}
