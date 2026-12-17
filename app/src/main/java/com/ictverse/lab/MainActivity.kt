package com.ictverse.lab
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val store = Store(applicationContext)
        setContent {
            MaterialTheme(darkColorScheme(primary = Color(0xFF2DD4BF), background = Color(0xFF1C1236), surface = Color(0xFF2A1D4D))) {
                Surface(Modifier.fillMaxSize()) { Box(Modifier.safeDrawingPadding()) { Root(store) } }
            }
        }
    }
}

@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(12.dp), content = content)

@Composable
fun Wide(text: String, onClick: () -> Unit) = Button(onClick, Modifier.fillMaxWidth()) { Text(text) }

@Composable
fun App(store: Store) {
    val p by store.progress.collectAsState(Progress())
    var screen by rememberSaveable { mutableStateOf("home") }
    var n by rememberSaveable { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    fun openLesson(i: Int) { n = i; screen = "lesson"; scope.launch { store.visit(i) } }
    BackHandler(screen != "home") { screen = when (screen) { "lesson" -> "lessons"; "challenge" -> "challenges"; "try" -> "lesson"; else -> "home" } }
    when (screen) {
        "home" -> Page {
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF5B21B6), Color(0xFF0F766E)))).padding(20.dp)) {
                Text("</> ICTVerse", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text("Explore the world of ICT.")
            }
            LinearProgressIndicator({ (p.lessons.size + p.solved.size).toFloat() / (lessons.size + challenges.size) }, Modifier.fillMaxWidth())
            Text("Lessons ${p.lessons.size}/${lessons.size}\nChallenges ${p.solved.size}/${challenges.size}\nStreak ${p.streak} day(s)")
            Wide("Continue learning") { openLesson(p.last.coerceIn(lessons.indices)) }
            Wide("All lessons") { screen = "lessons" }
            Wide("HTML Practice Lab") { screen = "lab" }
            Wide("Practical Challenges") { screen = "challenges" }
            Wide("MCQ Practice") { screen = "mcq" }
        }
        "lessons" -> Page { lessons.forEachIndexed { i, l -> Wide("${if ("$i" in p.lessons) "✓ " else ""}${i + 1}. ${l.title}") { openLesson(i) } } }
        "lesson" -> Page {
            val l = lessons[n]
            Text(l.title, style = MaterialTheme.typography.headlineSmall)
            Text(l.bn)
            Text("Syntax and example")
            Text(l.code, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            Text("Expected output")
            Preview(l.code, Modifier.fillMaxWidth().height(200.dp))
            Text("অনুশীলন: ${l.task}")
            Wide("Try it") { screen = "try" }
            Wide("Mark completed") { scope.launch { store.lesson(n) }; screen = "lessons" }
        }
        "try" -> Lab(lessons[n].code)
        "lab" -> Lab("<!DOCTYPE html>\n<html>\n<body>\n  <h1>Hello ICTVerse</h1>\n</body>\n</html>")
        "challenges" -> Page { challenges.forEachIndexed { i, c -> Wide("${if ("$i" in p.solved) "✓ " else ""}${i + 1}. ${c.task}") { n = i; screen = "challenge" } } }
        "challenge" -> {
            val c = challenges[n]
            var help by rememberSaveable(n) { mutableStateOf("") }
            var result by rememberSaveable(n) { mutableStateOf("Run to check") }
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState()).padding(8.dp)) {
                    Text(c.task)
                    Text("Required: ${c.need.joinToString()}")
                    Text(if ("$n" in p.solved) "✓ Completed" else result)
                    Row {
                        TextButton({ help = "Hint: ${c.hint}" }) { Text("Hint") }
                        TextButton({ help = c.solution }) { Text("Solution") }
                    }
                    if (help.isNotEmpty()) androidx.compose.foundation.text.selection.SelectionContainer { Text(help) }
                }
                Lab("<!-- Write your code -->\n") { code ->
                    val body = code.replace(Regex("<!--[\\s\\S]*?-->"), "")
                    val missing = c.need.filterNot { body.contains(it, ignoreCase = true) }
                    result = if (missing.isEmpty()) "Correct tags found" else "Missing: ${missing.joinToString()}"
                    if (missing.isEmpty()) scope.launch { store.solve(n) }
                }
            }
        }
        "mcq" -> Quiz(p.scores) { s -> scope.launch { store.score(s) } }
    }
}

@Composable
fun Quiz(history: String, save: (String) -> Unit) {
    var i by rememberSaveable { mutableIntStateOf(-1) }
    var picked by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var timed by rememberSaveable { mutableStateOf(false) }
    var left by rememberSaveable { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }
    fun start(t: Boolean) { timed = t; i = 0; picked = -1; score = 0; left = 150; done = false }
    fun finish() { if (!done) { done = true; save("$score/${mcqs.size}${if (timed) " (exam)" else ""}") } }
    LaunchedEffect(timed, done, i >= 0) {
        while (timed && !done && i >= 0) { delay(1000); left--; if (left <= 0) finish() }
    }
    Page {
        if (i < 0 || done) {
            if (done) Text("Score: $score/${mcqs.size}", style = MaterialTheme.typography.headlineMedium)
            Wide("Practice") { start(false) }
            Wide("Timed exam (150 s)") { start(true) }
            Text("Previous results\n$history")
        } else {
            val m = mcqs[i]
            if (timed) Text("Time left: $left s")
            Text("${i + 1}. ${m.q}")
            m.options.forEachIndexed { k, o ->
                val mark = if (picked < 0) "" else if (k == m.answer) "✓ " else if (k == picked) "✗ " else ""
                OutlinedButton({ if (picked < 0) { picked = k; if (k == m.answer) score++ } }, Modifier.fillMaxWidth()) { Text(mark + o) }
            }
            if (picked >= 0) {
                Text((if (picked == m.answer) "সঠিক! " else "ভুল। ") + m.why)
                Wide(if (i == mcqs.lastIndex) "Finish" else "Next") { if (i == mcqs.lastIndex) finish() else { i++; picked = -1 } }
            }
        }
    }
}
