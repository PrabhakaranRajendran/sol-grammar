package com.prabhu.sol.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prabhu.sol.data.Speech
import com.prabhu.sol.net.Issue

/** Returns a function that starts Google voice typing and passes the words to [onText]. */
@Composable
fun rememberVoiceInput(tag: String = "en-IN", onText: (String) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        if (r.resultCode == Activity.RESULT_OK) {
            r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let(onText)
        }
    }
    return {
        try {
            launcher.launch(Speech.voiceIntent(tag))
        } catch (e: ActivityNotFoundException) {
            ctx.toast("Voice typing isn't available on this phone")
        }
    }
}

/** A plain multi-line text box with a placeholder. */
@Composable
fun TextBox(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    minHeight: Int = 140,
) {
    Box(modifier.fillMaxWidth().heightIn(min = minHeight.dp)) {
        if (value.isEmpty()) Text(placeholder, color = S.Muted, fontSize = 16.sp)
        BasicTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = minHeight.dp),
            textStyle = TextStyle(fontSize = 16.sp, lineHeight = 26.sp, color = S.Ink, fontFamily = Poppins),
            cursorBrush = SolidColor(S.Green),
        )
    }
}

/** One suggestion card: what's wrong, the fix(es), and actions. */
@Composable
fun IssueCard(
    issue: Issue,
    flagged: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onApply: (String) -> Unit,
    onIgnore: () -> Unit,
    onAddWord: () -> Unit,
    onTurnOff: () -> Unit,
) {
    val color = S.kind(issue.kind)
    var menu by remember { mutableStateOf(false) }
    SCard(
        Modifier.fillMaxWidth(),
        color = if (selected) S.kindLight(issue.kind) else S.Card,
        padding = PaddingValues(0.dp),
        onClick = onSelect,
    ) {
        Row(Modifier.drawBehind { drawRect(color, size = Size(5.dp.toPx(), size.height)) }) {
            Column(Modifier.weight(1f).padding(start = 19.dp, end = 6.dp, top = 12.dp, bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(issue.title, fontWeight = FontWeight.SemiBold, color = color, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text(issue.kind.label, fontSize = 11.sp, color = S.Muted)
                    Box {
                        TextButton(onClick = { menu = true }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("⋯", color = S.Muted, fontSize = 18.sp) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Ignore here") }, onClick = { menu = false; onIgnore() })
                            if (issue.isSpelling) DropdownMenuItem(text = { Text("Add \"$flagged\" to my dictionary") }, onClick = { menu = false; onAddWord() })
                            DropdownMenuItem(text = { Text("Turn off this rule") }, onClick = { menu = false; onTurnOff() })
                            DropdownMenuItem(text = { Text("Look up \"${flagged.take(20)}\"") }, onClick = { menu = false; AppState.lookUp(flagged.trim()) })
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Text(
                        flagged.ifBlank { "␣" },
                        textDecoration = if (issue.replacements.isNotEmpty()) TextDecoration.LineThrough else null,
                        color = S.Muted,
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    if (issue.replacements.isNotEmpty()) Text("→", color = S.Muted, modifier = Modifier.align(Alignment.CenterVertically))
                    issue.replacements.take(if (selected) 6 else 3).forEachIndexed { idx, r ->
                        val first = idx == 0
                        Text(
                            r.ifEmpty { "(remove)" },
                            color = if (first) Color.White else S.GreenDark,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (first) S.Green else S.GreenLight)
                                .clickable { onApply(r) }
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
                if (selected || issue.replacements.isEmpty()) {
                    Text(issue.message, fontSize = 13.sp, color = S.Ink.copy(alpha = 0.8f), modifier = Modifier.padding(top = 8.dp))
                }
                if (selected) {
                    Row(Modifier.padding(top = 4.dp)) {
                        TextButton(onClick = onIgnore) { Text("Ignore", color = S.Muted) }
                        if (issue.isSpelling) TextButton(onClick = onAddWord) { Text("Add to dictionary", color = S.Muted) }
                    }
                }
            }
        }
    }
}

/** Shown on AI features when no Gemini key is set. */
@Composable
fun AiSetupCard(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    SCard(modifier.fillMaxWidth(), color = S.PurpleLight) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AutoAwesome, null, tint = S.Purple)
            Text("Turn on AI tools (free)", fontWeight = FontWeight.Bold, color = S.Purple, modifier = Modifier.padding(start = 8.dp))
        }
        Text(
            "Paraphrase, formal/friendly tone, summaries, emails and better Tamil translation use Google Gemini. " +
                "It's free with your own key — takes 1 minute:",
            fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            "1. Open aistudio.google.com/apikey and sign in with Gmail\n2. Tap \"Create API key\" and copy it\n3. Paste it in Sol › Settings › AI",
            fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp), lineHeight = 20.sp,
        )
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { ctx.openUrl("https://aistudio.google.com/apikey") }, shape = RoundedCornerShape(12.dp)) { Text("Get free key", color = S.Purple) }
            Button(
                onClick = { AppState.overlay = Overlay.SETTINGS },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = S.Purple),
            ) { Text("Paste key") }
        }
    }
}

@Composable
fun MicButton(tag: String = "en-IN", onText: (String) -> Unit) {
    val start = rememberVoiceInput(tag, onText)
    RoundIcon(Icons.Rounded.Mic, "Voice typing", onClick = start)
}

/** Joins voice text onto existing text with a space. */
fun appendSpoken(existing: String, spoken: String): String =
    if (existing.isBlank()) spoken.replaceFirstChar { it.uppercase() }
    else existing.trimEnd() + " " + spoken
