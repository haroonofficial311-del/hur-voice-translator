package com.hur.translator.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

private val speechTags = mapOf(
    "ur" to "ur-PK", "en" to "en-US", "ar" to "ar-SA",
    "hi" to "hi-IN", "fa" to "fa-IR", "zh" to "zh-CN"
)

/** Uses the phone's own speech screen, so this app never records audio itself. */
@Composable
fun MicButton(
    code: String,
    onText: (String) -> Unit,
    onMessage: (String) -> Unit,
    label: String = "🎤 Speak",
    enabled: Boolean = true
) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val words = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (result.resultCode == Activity.RESULT_OK && words != null) onText(words)
        else onMessage("No speech was received. Try again.")
    }
    Button(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        enabled = enabled,
        onClick = {
            if (code == "auto") {
                onMessage("To speak, first choose your language in From.")
            } else {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechTags[code] ?: code)
                    .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                try { launcher.launch(intent) } catch (e: ActivityNotFoundException) {
                    onMessage("This phone has no voice typing service. Install or enable one.")
                }
            }
        }
    ) { Text(label) }
}

@Composable
fun ListenControls(text: String, code: String, onMessage: (String) -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    val tts = remember { TextToSpeech(context.applicationContext) { ready = it == TextToSpeech.SUCCESS } }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }
    LaunchedEffect(text) { tts.stop() }

    Row {
        TextButton(enabled = ready, onClick = {
            if (tts.setLanguage(Locale.forLanguageTag(code)) < TextToSpeech.LANG_AVAILABLE) {
                onMessage("No voice for this language. Add it in your phone's text-to-speech settings.")
            } else {
                tts.setSpeechRate(speed)
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "translation")
            }
        }) { Text("🔊 Listen") }
        TextButton({ tts.stop() }) { Text("Stop") }
    }
    Text("Voice speed: ${"%.1f".format(speed)}x")
    Slider(speed, { speed = it }, valueRange = 0.5f..1.5f)
}
