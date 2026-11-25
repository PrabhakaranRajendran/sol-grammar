package com.prabhu.sol.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prabhu.sol.data.Prefs
import com.prabhu.sol.data.Speech
import com.prabhu.sol.learn.Lessons

@Composable
fun LearnScreen() {
    var open by remember { mutableStateOf<String?>(null) }
    var quiz by remember { mutableStateOf<List<Lessons.Question>?>(null) }

    BackHandler(enabled = open != null || quiz != null) { open = null; quiz = null }

    when {
        quiz != null -> QuizView(quiz!!) { quiz = null }
        open != null -> LessonView(open!!) { open = null }
        else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            ScreenHeader("Learn", "Small daily lessons to write better English")

            val w = Lessons.wordOfTheDay()
            SectionTitle("Word of the day")
            SCard(Modifier.fillMaxWidth(), color = S.GreenLight, onClick = { AppState.lookUp(w.word) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(w.word, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = S.GreenDark, modifier = Modifier.weight(1f))
                    IconButton(onClick = { Speech.speak(w.word) }) { Icon(Icons.Rounded.VolumeUp, "Listen", tint = S.GreenDark) }
                }
                Text(w.meaning, fontSize = 14.sp)
                Text("“${w.example}”", fontSize = 13.sp, color = S.Muted, fontStyle = FontStyle.Italic, modifier = Modifier.padding(top = 4.dp))
            }

            SectionTitle("Daily quiz")
            SCard(Modifier.fillMaxWidth(), color = S.PurpleLight) {
                Text("5 quick questions", fontWeight = FontWeight.Bold, color = S.Purple)
                Text(
                    "Best score: ${Prefs.quizBest}/5 · Streak: ${Prefs.quizStreak} day${if (Prefs.quizStreak == 1) "" else "s"} 🔥",
                    fontSize = 13.sp, color = S.Purple,
                )
                Spacer(Modifier.height(10.dp))
                PrimaryButton("Start quiz", color = S.Purple) { quiz = Lessons.quiz.shuffled().take(5) }
            }

            SectionTitle("Lessons")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Lessons.lessons.forEach { l ->
                    SCard(Modifier.fillMaxWidth(), onClick = { open = l.id }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(l.emoji, fontSize = 26.sp)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(l.title, fontWeight = FontWeight.SemiBold)
                                Text(l.subtitle, fontSize = 12.sp, color = S.Muted)
                            }
                            Icon(Icons.Rounded.ChevronRight, null, tint = S.Muted)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LessonView(id: String, onBack: () -> Unit) {
    val lesson = Lessons.lessons.first { it.id == id }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
            Text("${lesson.emoji} ${lesson.title}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        when (id) {
            "mistakes" -> FixList(Lessons.commonMistakes)
            "indian" -> FixList(Lessons.indianEnglish)
            "confusing" -> PairList(Lessons.confusing)
            "articles" -> PairList(Lessons.articles)
            "email" -> PairList(Lessons.emailPhrases)
            "prepositions" -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val colors = listOf(Color(0xFF7C4DDB), Color(0xFF2E9E3E), Color(0xFFF26B1D), Color(0xFFE5484D), Color(0xFF3B5BDB), Color(0xFFE64FA8), S.GreenDark, S.Amber)
                Lessons.prepositions.forEachIndexed { i, g ->
                    val c = colors[i % colors.size]
                    SCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(g.word, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp,
                                modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(c).padding(horizontal = 16.dp, vertical = 4.dp))
                            Text(g.rule, fontSize = 13.sp, color = S.Muted, modifier = Modifier.padding(start = 12.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            g.examples.forEach { ex ->
                                Text(ex, color = c, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(c.copy(alpha = 0.1f)).clickable { Speech.speak(ex) }.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }
            "tenses" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Lessons.tenses.forEach { t ->
                    SCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                        Row {
                            Text(t.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(t.form, fontSize = 12.sp, color = S.Green, fontWeight = FontWeight.Medium)
                        }
                        Text(t.example, fontSize = 15.sp, modifier = Modifier.padding(top = 4.dp))
                        Text(t.use, fontSize = 12.sp, color = S.Muted)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun FixList(items: List<Lessons.Fix>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { f ->
            SCard(Modifier.fillMaxWidth()) {
                Row { Text("❌ ", fontSize = 14.sp); Text(f.wrong, color = S.Red, textDecoration = TextDecoration.LineThrough, fontSize = 15.sp) }
                Row(Modifier.padding(top = 4.dp)) { Text("✅ ", fontSize = 14.sp); Text(f.right, color = S.GreenDark, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                Text(f.why, fontSize = 13.sp, color = S.Muted, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@Composable
private fun PairList(items: List<Lessons.Pair2>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { p ->
            SCard(Modifier.fillMaxWidth()) {
                Text(p.title, fontWeight = FontWeight.Bold, color = S.GreenDark, fontSize = 16.sp)
                Text(p.explain, fontSize = 13.sp, color = S.Muted, modifier = Modifier.padding(top = 2.dp))
                p.examples.forEach { Text("• $it", fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp)) }
            }
        }
    }
}

@Composable
private fun QuizView(questions: List<Lessons.Question>, onDone: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDone) { Icon(Icons.Rounded.ArrowBack, "Back") }
            Text("Daily quiz", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (!finished) Text("${index + 1}/${questions.size}", color = S.Muted)
        }
        if (!finished) LinearProgressIndicator(
            progress = { (index + (if (picked != null) 1 else 0)) / questions.size.toFloat() },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), color = S.Purple, trackColor = S.PurpleLight,
        )

        if (finished) {
            Spacer(Modifier.height(30.dp))
            SCard(Modifier.fillMaxWidth(), color = S.PurpleLight) {
                Text(if (score == questions.size) "🏆 Perfect!" else if (score >= 3) "👏 Well done!" else "💪 Keep practising!", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("You scored $score out of ${questions.size}", fontSize = 16.sp, modifier = Modifier.padding(top = 6.dp))
                Text("Streak: ${Prefs.quizStreak} day${if (Prefs.quizStreak == 1) "" else "s"} 🔥", color = S.Purple, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("Done", color = S.Purple, onClick = onDone)
                    OutlinedButton(onClick = { AppState.tab = Tab.LEARN; onDone() }, shape = RoundedCornerShape(14.dp)) { Text("Lessons", color = S.Purple) }
                }
            }
        } else {
        val q = questions[index]
        Spacer(Modifier.height(12.dp))
        Text("Choose the correct word:", color = S.Muted, fontSize = 13.sp)
        Text(q.sentence, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, lineHeight = 32.sp, modifier = Modifier.padding(vertical = 12.dp))
        q.options.forEachIndexed { i, opt ->
            val state = when {
                picked == null -> 0
                i == q.answer -> 1
                i == picked -> 2
                else -> 0
            }
            val bg = when (state) { 1 -> S.GreenLight; 2 -> S.RedLight; else -> S.Card }
            val fg = when (state) { 1 -> S.GreenDark; 2 -> S.Red; else -> S.Ink }
            SCard(
                Modifier.fillMaxWidth().padding(bottom = 10.dp),
                color = bg,
                padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                onClick = if (picked == null) { { picked = i; if (i == q.answer) score += 1 } } else null,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(('A' + i).toString(), fontWeight = FontWeight.Bold, color = S.Muted, modifier = Modifier.width(26.dp))
                    Text(opt, fontSize = 17.sp, color = fg, fontWeight = if (state != 0) FontWeight.SemiBold else FontWeight.Normal, modifier = Modifier.weight(1f))
                    if (state == 1) Text("✅") else if (state == 2) Text("❌")
                }
            }
        }
        if (picked != null) {
            Text("💡 " + q.why, fontSize = 14.sp, color = S.Ink, modifier = Modifier.padding(vertical = 6.dp))
            Spacer(Modifier.height(8.dp))
            PrimaryButton(if (index == questions.lastIndex) "See score" else "Next", Modifier.fillMaxWidth(), color = S.Purple) {
                if (index == questions.lastIndex) {
                    finished = true
                    recordQuiz(score)
                } else {
                    index++; picked = null
                }
            }
        }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun recordQuiz(score: Int) {
    if (score > Prefs.quizBest) Prefs.quizBest = score
    val today = System.currentTimeMillis() / 86_400_000L
    val last = Prefs.quizLastDay
    Prefs.quizStreak = when (today - last) {
        0L -> Prefs.quizStreak.coerceAtLeast(1)
        1L -> Prefs.quizStreak + 1
        else -> 1
    }
    Prefs.quizLastDay = today
}
