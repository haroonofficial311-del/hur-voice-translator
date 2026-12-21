package com.hur.translator.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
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

/** Listens inside the app, using the phone's speech service, and shows words as they arrive. */
@Composable
fun MicButton(
    code: String,
    onText: (String) -> Unit,
    onMessage: (String) -> Unit,
    label: String = "🎤 Speak",
    enabled: Boolean = true
) {
    val context = LocalContext.current
    var recognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var live by remember { mutableStateOf("") }
    val deliver by rememberUpdatedState(onText)
    val report by rememberUpdatedState(onMessage)

    fun finish() {
        recognizer?.destroy()
        recognizer = null
        live = ""
    }
    DisposableEffect(Unit) { onDispose { recognizer?.destroy() } }

    fun words(bundle: Bundle?) =
        bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()

    fun start() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            report("This phone has no speech service. Install Speech Services by Google from the Play Store.")
            return
        }
        val created = SpeechRecognizer.createSpeechRecognizer(context)
        created.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { live = "Listening… speak now" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onPartialResults(partialResults: Bundle?) {
                val text = words(partialResults)
                if (text.isNotEmpty()) live = text
            }
            override fun onResults(results: Bundle?) {
                val text = words(results)
                finish()
                if (text.isNotEmpty()) deliver(text) else report("No speech was heard. Try again.")
            }
            override fun onError(error: Int) {
                finish()
                report(when (error) {
                    1, 2 -> "Speech needs a better internet connection."
                    3 -> "The microphone could not record. Close other apps using it."
                    6, 7 -> "No speech was understood. Speak closer to the phone."
                    8 -> "The speech service is busy. Wait a moment."
                    9 -> "Allow microphone access for HUR and for your speech service."
                    12, 13 -> "Your speech service does not offer this language right now."
                    else -> "Speech service error $error. Update Speech Services by Google."
                })
            }
        })
        recognizer = created
        created.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechTags[code] ?: code)
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        )
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) start()
        else report("HUR needs the microphone to hear you. Allow it in Settings, Apps, HUR, Permissions.")
    }

    Column {
        Button(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            enabled = enabled || recognizer != null,
            onClick = {
                when {
                    recognizer != null -> recognizer?.stopListening()
                    code == "auto" -> report("To speak, first choose your language in From.")
                    context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> start()
                    else -> permission.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        ) { Text(if (recognizer != null) "⏹ Stop listening" else label) }
        if (live.isNotEmpty()) Text(live, style = MaterialTheme.typography.titleMedium)
    }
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
