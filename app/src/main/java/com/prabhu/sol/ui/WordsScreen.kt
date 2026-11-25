package com.prabhu.sol.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.nl.translate.TranslateLanguage
import com.prabhu.sol.data.Prefs
import com.prabhu.sol.data.Speech
import com.prabhu.sol.learn.Lessons
import com.prabhu.sol.net.Dictionary
import com.prabhu.sol.net.NetError
import com.prabhu.sol.net.Translator
import kotlinx.coroutines.launch

/** Dictionary, synonyms and Tamil meaning. */
@Composable
fun WordsScreen() {
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf(AppState.wordQuery) }
    var entry by remember { mutableStateOf<Dictionary.Entry?>(null) }
    var notFound by remember { mutableStateOf<List<String>?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var tamil by remember { mutableStateOf<String?>(null) }
    var tamilBusy by remember { mutableStateOf(false) }
    var recents by remember { mutableStateOf(Prefs.recentWords) }
    var favs by remember { mutableStateOf(Prefs.favouriteWords) }

    fun search(w: String) {
        val word = w.trim()
        if (word.isEmpty()) return
        query = word
        AppState.wordQuery = word
        focus.clearFocus()
        loading = true; error = null; entry = null; notFound = null; tamil = null
        scope.launch {
            try {
                val e = Dictionary.lookup(word)
                if (e == null) {
                    notFound = Dictionary.suggestions(word)
                } else {
                    entry = e
                    recents = (listOf(e.word) + recents.filter { !it.equals(e.word, true) }).take(15)
                    Prefs.recentWords = recents
                }
            } catch (ex: NetError) {
                error = ex.message
            } catch (ex: Exception) {
                error = "Couldn't look that up. Try again."
            } finally {
                loading = false
            }
        }
    }

    // Opened from "Look up" in the checker.
    LaunchedEffect(AppState.wordQuery) {
        val q = AppState.wordQuery
        if (q.isNotBlank() && entry?.word?.equals(q, true) != true && !loading) search(q)
    }

    val voice = rememberVoiceInput { search(it.split(" ").first()) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        ScreenHeader("Words", "Meaning, synonyms, pronunciation, தமிழ்")
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search a word…") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = {
                Row {
                    if (query.isNotEmpty()) IconButton(onClick = { query = ""; AppState.wordQuery = ""; entry = null; notFound = null; error = null }) { Icon(Icons.Rounded.Close, "Clear") }
                    IconButton(onClick = voice) { Icon(Icons.Rounded.Mic, "Voice", tint = S.GreenDark) }
                }
            },
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search(query) }),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = S.Card, unfocusedContainerColor = S.Card),
        )

        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 10.dp), color = S.Green)
        error?.let { Text(it, color = S.Red, modifier = Modifier.padding(top = 10.dp)) }

        notFound?.let { sugg ->
            Spacer(Modifier.height(14.dp))
            SCard(Modifier.fillMaxWidth()) {
                Text("No meaning found for \"$query\"", fontWeight = FontWeight.SemiBold)
                if (sugg.isNotEmpty()) {
                    Text("Did you mean:", fontSize = 13.sp, color = S.Muted, modifier = Modifier.padding(top = 8.dp, bottom = 6.dp))
                    WordChips(sugg) { search(it) }
                }
            }
        }

        entry?.let { e ->
            Spacer(Modifier.height(14.dp))
            SCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.word, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = S.GreenDark)
                        e.phonetic?.let { Text(it, color = S.Muted, fontSize = 14.sp) }
                    }
                    RoundIcon(Icons.Rounded.VolumeUp, "Pronounce") {
                        val url = e.audioUrl
                        if (url != null) Speech.playUrl(url) { Speech.speak(e.word) } else Speech.speak(e.word)
                    }
                    Spacer(Modifier.width(8.dp))
                    val fav = favs.any { it.equals(e.word, true) }
                    RoundIcon(if (fav) Icons.Rounded.Star else Icons.Rounded.StarBorder, "Favourite", tint = if (fav) S.Amber else S.GreenDark) {
                        favs = if (fav) favs.filter { !it.equals(e.word, true) } else listOf(e.word) + favs
                        Prefs.favouriteWords = favs
                    }
                }
                Spacer(Modifier.height(10.dp))
                // Tamil meaning via on-device translation.
                if (tamil == null) {
                    OutlinedButton(
                        onClick = {
                            tamilBusy = true
                            scope.launch {
                                tamil = try { Translator.translate(e.word, TranslateLanguage.ENGLISH, TranslateLanguage.TAMIL) } catch (ex: Exception) { ctx.toast(ex.message ?: "Couldn't translate"); null }
                                tamilBusy = false
                            }
                        },
                        enabled = !tamilBusy,
                        shape = RoundedCornerShape(12.dp),
                    ) { Text(if (tamilBusy) "Getting தமிழ் meaning… (first time downloads ~30 MB)" else "தமிழ் meaning", color = S.GreenDark, fontSize = 13.sp) }
                } else {
                    Text("தமிழ்: $tamil", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = S.GreenDark)
                }
            }

            e.meanings.forEach { m ->
                Spacer(Modifier.height(10.dp))
                SCard(Modifier.fillMaxWidth()) {
                    Text(m.partOfSpeech, fontStyle = FontStyle.Italic, color = S.Green, fontWeight = FontWeight.SemiBold)
                    m.senses.forEachIndexed { i, sense ->
                        Text("${i + 1}. ${sense.definition}", fontSize = 15.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 6.dp))
                        sense.example?.let { Text("“$it”", fontSize = 13.sp, color = S.Muted, fontStyle = FontStyle.Italic, modifier = Modifier.padding(start = 16.dp, top = 2.dp)) }
                    }
                }
            }
            if (e.synonyms.isNotEmpty()) { SectionTitle("Synonyms"); WordChips(e.synonyms) { search(it) } }
            if (e.antonyms.isNotEmpty()) { SectionTitle("Opposites"); WordChips(e.antonyms, red = true) { search(it) } }
            if (e.similar.isNotEmpty()) { SectionTitle("Similar meaning"); WordChips(e.similar) { search(it) } }
        }

        if (entry == null && notFound == null && !loading) {
            val w = Lessons.wordOfTheDay()
            SectionTitle("Word of the day")
            SCard(Modifier.fillMaxWidth(), color = S.GreenLight, onClick = { search(w.word) }) {
                Text(w.word, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = S.GreenDark)
                Text(w.meaning, fontSize = 14.sp)
                Text("“${w.example}”", fontSize = 13.sp, color = S.Muted, fontStyle = FontStyle.Italic, modifier = Modifier.padding(top = 4.dp))
            }
            if (favs.isNotEmpty()) { SectionTitle("⭐ Favourites"); WordChips(favs) { search(it) } }
            if (recents.isNotEmpty()) { SectionTitle("Recent"); WordChips(recents) { search(it) } }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun WordChips(words: List<String>, red: Boolean = false, onClick: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        words.forEach { w ->
            Pill(w, color = if (red) S.Red else S.GreenDark, light = if (red) S.RedLight else S.Card) { onClick(w) }
        }
    }
}
