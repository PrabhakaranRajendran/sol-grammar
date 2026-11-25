package com.prabhu.sol

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prabhu.sol.data.Prefs
import com.prabhu.sol.net.Gemini
import com.prabhu.sol.net.NetError
import com.prabhu.sol.ui.*
import kotlinx.coroutines.launch

/**
 * Opens over any app when you select text and tap "Check with Sol".
 * "Replace" puts the corrected text back into that app.
 */
class QuickFixActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val original = intent?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
        val readOnly = intent?.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false) ?: false
        setContent {
            SolTheme {
                QuickFix(
                    original = original,
                    readOnly = readOnly,
                    onReplace = { text ->
                        setResult(RESULT_OK, Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, text))
                        finish()
                    },
                    onOpenApp = { text ->
                        AppState.openInChecker(text)
                        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        finish()
                    },
                    onClose = { finish() },
                )
            }
        }
    }
}

@Composable
private fun QuickFix(
    original: String,
    readOnly: Boolean,
    onReplace: (String) -> Unit,
    onOpenApp: (String) -> Unit,
    onClose: () -> Unit,
) {
    val s = remember { CheckSession(original) }
    val clip = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var aiBusy by remember { mutableStateOf(false) }
    val ctx = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(s.text) {
        if (!s.upToDate && s.text.isNotBlank()) {
            if (s.lastChecked != null) kotlinx.coroutines.delay(1200)
            s.check(saveHistory = true)
        }
    }

    fun aiRewrite(mode: Gemini.Mode) {
        aiBusy = true
        scope.launch {
            try {
                s.setText(Gemini.rewrite(s.text, mode), newSession = false)
            } catch (e: NetError) {
                s.error = e.message
            } catch (e: Exception) {
                s.error = "AI failed. Try again."
            } finally {
                aiBusy = false
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(S.Bg)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .navigationBarsPadding()
                .imePadding()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(S.Green), contentAlignment = Alignment.Center) {
                    Text("S", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text("Check with Sol", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    val status = when {
                        s.checking || aiBusy -> "Checking…"
                        s.error != null -> s.error!!
                        !s.upToDate -> "…"
                        s.issues.isEmpty() -> "✅ No issues found"
                        else -> "${s.issues.size} suggestion${if (s.issues.size == 1) "" else "s"}"
                    }
                    Text(status, fontSize = 12.sp, color = if (s.error != null || (s.issues.isNotEmpty() && s.upToDate)) S.Red else S.Muted)
                }
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close") }
            }
            if (s.checking || aiBusy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 6.dp), color = S.Green)

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Spacer(Modifier.height(10.dp))
                SCard(Modifier.fillMaxWidth()) {
                    BasicTextField(
                        value = s.value,
                        onValueChange = { s.onValueChange(it) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                        textStyle = TextStyle(fontSize = 16.sp, lineHeight = 26.sp, color = S.Ink, fontFamily = Poppins),
                        cursorBrush = SolidColor(S.Green),
                        visualTransformation = IssueHighlighter(s.issues, null, s.selectedKey),
                    )
                }
                if (Prefs.hasAi) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(Gemini.Mode.FIX, Gemini.Mode.FORMAL, Gemini.Mode.FRIENDLY, Gemini.Mode.SHORTEN, Gemini.Mode.WHATSAPP).forEach { m ->
                            Pill(m.label, color = S.Purple, light = S.PurpleLight, leading = m.emoji) { if (!aiBusy) aiRewrite(m) }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    s.issues.sortedBy { if (it.key == s.selectedKey) -1 else it.offset }.forEach { issue ->
                        val flagged = s.text.substring(issue.offset.coerceAtMost(s.text.length), issue.end.coerceAtMost(s.text.length))
                        IssueCard(
                            issue = issue,
                            flagged = flagged,
                            selected = issue.key == s.selectedKey,
                            onSelect = { s.selectedKey = if (s.selectedKey == issue.key) null else issue.key },
                            onApply = { s.apply(issue, it) },
                            onIgnore = { s.ignore(issue) },
                            onAddWord = { s.addToDictionary(issue) },
                            onTurnOff = { s.turnOffRule(issue) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val fixable = s.issues.count { it.replacements.isNotEmpty() }
                if (fixable > 0 && s.upToDate) {
                    OutlinedButton(onClick = { s.fixAll() }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Fix all ($fixable)", color = S.GreenDark)
                    }
                } else {
                    OutlinedButton(onClick = { onOpenApp(s.text) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Open in Sol", color = S.GreenDark)
                    }
                }
                if (readOnly) {
                    PrimaryButton("Copy", Modifier.weight(1f)) {
                        clip.setText(AnnotatedString(s.text)); ctx.toast("Copied"); onClose()
                    }
                } else {
                    PrimaryButton(if (s.text == original) "Done" else "Replace", Modifier.weight(1f)) {
                        if (s.text == original) onClose() else onReplace(s.text)
                    }
                }
            }
        }
    }
}
