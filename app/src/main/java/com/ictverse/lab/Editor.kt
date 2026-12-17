package com.ictverse.lab
import android.webkit.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView

private val rules = listOf(Regex("</?[A-Za-z!][^>]*>?") to Color(0xFF5EEAD4),
    Regex("\"[^\"\n]*\"") to Color(0xFFFCD34D), Regex("<!--[\\s\\S]*?-->") to Color(0xFF8B83A8))
private val highlight = VisualTransformation { t ->
    val b = AnnotatedString.Builder(t.text)
    rules.forEach { (r, col) -> r.findAll(t.text).forEach { b.addStyle(SpanStyle(color = col), it.range.first, it.range.last + 1) } }
    TransformedText(b.toAnnotatedString(), OffsetMapping.Identity)
}

private fun indent(old: TextFieldValue, new: TextFieldValue): TextFieldValue {
    val i = new.selection.start
    if (new.text.length != old.text.length + 1 || i == 0 || new.text[i - 1] != '\n') return new
    val prev = new.text.substring(0, i - 1).substringAfterLast('\n')
    var pad = prev.takeWhile { it == ' ' }
    val tag = Regex("<([a-zA-Z][a-zA-Z0-9]*)[^>]*>$").find(prev.trimEnd())?.groupValues?.get(1)?.lowercase()
    if (tag != null && tag !in listOf("br", "hr", "img", "input", "meta")) pad += "  "
    return TextFieldValue(new.text.substring(0, i) + pad + new.text.substring(i), TextRange(i + pad.length))
}

@Composable
fun Lab(start: String, onRun: (String) -> Unit = {}) {
    var code by rememberSaveable(start, stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(start)) }
    var undo by remember(start) { mutableStateOf(listOf<TextFieldValue>()) }
    var redo by remember(start) { mutableStateOf(listOf<TextFieldValue>()) }
    var tab by rememberSaveable(start) { mutableIntStateOf(0) }
    var output by rememberSaveable(start) { mutableStateOf("") }
    val clip = LocalClipboardManager.current
    fun set(v: TextFieldValue) {
        if (v.text != code.text) { undo = (undo + code).takeLast(100); redo = emptyList() }
        code = v
    }
    fun insert(s: String, back: Int = 0) {
        val t = code.text.replaceRange(code.selection.min, code.selection.max, s)
        set(TextFieldValue(t, TextRange(code.selection.min + s.length - back)))
    }
    Column(Modifier.fillMaxSize()) {
        TabRow(tab) { listOf("Editor", "Preview").forEachIndexed { i, s -> Tab(tab == i, { tab = i }, text = { Text(s) }) } }
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            Button({ output = code.text; tab = 1; onRun(code.text) }) { Text("▶ Run") }
            TextButton({ undo.lastOrNull()?.let { redo = redo + code; code = it; undo = undo.dropLast(1) } }) { Text("Undo") }
            TextButton({ redo.lastOrNull()?.let { undo = undo + code; code = it; redo = redo.dropLast(1) } }) { Text("Redo") }
            TextButton({ clip.setText(AnnotatedString(code.text)) }) { Text("Copy") }
            TextButton({ clip.getText()?.let { insert(it.text) } }) { Text("Paste") }
            TextButton({ set(TextFieldValue("")) }) { Text("Clear") }
            TextButton({ set(TextFieldValue(start)); output = "" }) { Text("Reset") }
        }
        if (tab == 0) {
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                listOf("h1", "p", "b", "a", "ul", "li", "table", "tr", "td", "form", "select", "option").forEach { n ->
                    TextButton({ insert("<$n></$n>", n.length + 3) }) { Text("<$n>") }
                }
            }
            val style = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 20.sp)
            Row(Modifier.weight(1f).fillMaxWidth().background(Color(0xFF130D26)).verticalScroll(rememberScrollState()).padding(8.dp)) {
                Text((1..code.text.count { it == '\n' } + 1).joinToString("\n"), style = style.copy(color = Color.Gray))
                Box(Modifier.padding(start = 12.dp).weight(1f).horizontalScroll(rememberScrollState())) {
                    BasicTextField(code, { set(indent(code, it)) }, textStyle = style, visualTransformation = highlight,
                        cursorBrush = SolidColor(Color.White), modifier = Modifier.widthIn(min = 320.dp),
                        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii))
                }
            }
        } else Preview(output, Modifier.weight(1f).fillMaxWidth())
    }
}

// No JavaScript bridge, no file/content access, no network.
@Composable
fun Preview(html: String, modifier: Modifier) = AndroidView(modifier = modifier, factory = { ctx ->
    WebView(ctx).apply {
        settings.javaScriptEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.blockNetworkLoads = true
        webChromeClient = WebChromeClient()
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest) = true
        }
    }
}, update = { if (it.tag != html) { it.tag = html; it.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null) } },
    onRelease = { it.destroy() })
