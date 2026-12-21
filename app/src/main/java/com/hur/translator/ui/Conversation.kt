package com.hur.translator.ui

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hur.translator.core.History
import com.hur.translator.core.MlKitEngine
import kotlinx.coroutines.launch
import java.util.Locale

private const val SEP = "\u001F"

@Composable
fun ConversationScreen() {
    var langA by rememberSaveable { mutableStateOf("ur") }
    var langB by rememberSaveable { mutableStateOf("en") }
    var flipped by rememberSaveable { mutableStateOf(false) }
    // Each turn is: speaker, original words, translation, translation language. Also saved in History.
    var turns by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val tts = remember { TextToSpeech(context.applicationContext) {} }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    fun speak(text: String, code: String) {
        if (tts.setLanguage(Locale.forLanguageTag(code)) < TextToSpeech.LANG_AVAILABLE) {
            message = "This phone has no voice for that language. Read the text instead."
        } else tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "turn")
    }

    fun handle(speaker: String, words: String) {
        val from = if (speaker == "A") langA else langB
        val to = if (speaker == "A") langB else langA
        scope.launch {
            busy = true
            message = "Translating. A new language is downloaded first (about 30 MB)."
            try {
                val have = MlKitEngine.downloaded()
                listOf(from, to).distinct().filter { it != "en" && it !in have }
                    .forEach { MlKitEngine.download(it) }
                val result = MlKitEngine.translate(words, from, to)
                History.add(from, to, words, result)
                turns = ArrayList(turns + listOf(speaker, words, result, to).joinToString(SEP))
                message = ""
                speak(result, to)
            } catch (e: Exception) {
                message = "Translation failed. Check internet and free storage, then try again."
            } finally { busy = false }
        }
    }

    @Composable
    fun Person(id: String, code: String, modifier: Modifier, pick: (String) -> Unit) {
        Column(modifier) {
            LanguagePicker("Person $id", code, false, pick)
            MicButton(code, { handle(id, it) }, { message = it }, "🎤 Person $id speaks", !busy)
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Person("B", langB, Modifier.rotate(if (flipped) 180f else 0f)) { langB = it }
        Row {
            TextButton({ flipped = !flipped }) { Text("Flip top side") }
            TextButton({ tts.stop() }) { Text("Stop voice") }
            TextButton({ tts.stop(); turns = arrayListOf(); message = "" }, enabled = !busy) { Text("Clear") }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (message.isNotEmpty()) Text(message)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(turns.asReversed()) { turn ->
                val (speaker, words, result, to) = turn.split(SEP, limit = 4)
                Card(onClick = { speak(result, to) }, modifier = Modifier.fillMaxWidth()) {
                    // With flip on, what Person A said is turned to face Person B.
                    Column(Modifier.fillMaxWidth().rotate(if (flipped && speaker == "A") 180f else 0f).padding(12.dp)) {
                        Text("Person $speaker: $words", style = MaterialTheme.typography.bodySmall)
                        Text(result, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
        Text("Translated by Google", style = MaterialTheme.typography.bodySmall)
        Person("A", langA, Modifier) { langA = it }
    }
}
