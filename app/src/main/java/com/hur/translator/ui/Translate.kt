package com.hur.translator.ui

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.hur.translator.core.History
import com.hur.translator.core.MlKitEngine
import kotlinx.coroutines.launch

private const val AUTO = "auto"

fun nameOf(code: String) =
    MlKitEngine.languages.firstOrNull { it.code == code }?.name ?: "Detect language"

@Composable
fun TranslateScreen() {
    var from by rememberSaveable { mutableStateOf(AUTO) }
    var to by rememberSaveable { mutableStateOf("ur") }
    var input by rememberSaveable { mutableStateOf("") }
    var output by rememberSaveable { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var installed by remember { mutableStateOf(emptySet<String>()) }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    fun work(block: suspend () -> Unit) = scope.launch {
        busy = true
        try { block() } catch (e: Exception) {
            message = "That did not work. Check internet and free storage, then try again."
        } finally { busy = false }
    }
    LaunchedEffect(Unit) { work { installed = MlKitEngine.downloaded() } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LanguagePicker("From", from, true) { from = it; output = ""; message = "" }
        LanguagePicker("To", to, false) { to = it; output = ""; message = "" }
        TextButton(
            enabled = from != AUTO && !busy,
            onClick = { from = to.also { to = from }; input = output.ifEmpty { input }; output = "" }
        ) { Text("Swap languages") }

        MicButton(from, { input = it; output = ""; message = "Check the words, then tap Translate." }, { message = it })
        OutlinedTextField(
            input, { input = it; output = ""; message = "" },
            Modifier.fillMaxWidth(), label = { Text("Type or paste text") }, minLines = 3
        )
        Button(
            enabled = input.isNotBlank() && !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val text = input
                val target = to
                val chosen = from
                message = ""
                output = ""
                work {
                    val source = if (chosen == AUTO) MlKitEngine.detect(text) else chosen
                    if (source == null) {
                        message = "Could not detect the language. Choose it in From."
                    } else {
                        installed = MlKitEngine.downloaded()
                        val missing = listOf(source, target).filter { it != "en" && it !in installed }.distinct()
                        if (missing.isNotEmpty()) {
                            message = "Downloading ${missing.joinToString { nameOf(it) }} (about 30 MB each)"
                            missing.forEach { MlKitEngine.download(it) }
                            installed = MlKitEngine.downloaded()
                        }
                        output = MlKitEngine.translate(text, source, target)
                        History.add(source, target, text, output)
                        message = "${nameOf(source)} to ${nameOf(target)}"
                    }
                }
            }
        ) { Text("Translate") }
        Text("The first use of a language downloads it and may use mobile data.", style = MaterialTheme.typography.bodySmall)

        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (message.isNotEmpty()) Text(message)
        if (output.isNotEmpty()) {
            Card(Modifier.fillMaxWidth()) { Text(output, Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge) }
            Text("Translated by Google", style = MaterialTheme.typography.bodySmall)
            ListenControls(output, to) { message = it }
            Row {
                TextButton({ clipboard.setText(AnnotatedString(output)) }) { Text("Copy") }
                TextButton({
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, output)
                    context.startActivity(Intent.createChooser(send, "Share translation"))
                }) { Text("Share") }
                TextButton({ input = ""; output = ""; message = "" }) { Text("Clear") }
            }
        }

        val removable = installed - "en"
        if (removable.isNotEmpty()) Text("Downloaded languages", style = MaterialTheme.typography.titleMedium)
        removable.forEach { code ->
            TextButton(enabled = !busy, onClick = {
                work { MlKitEngine.delete(code); installed = MlKitEngine.downloaded() }
            }) { Text("Delete ${nameOf(code)}") }
        }
    }
}

@Composable
fun LanguagePicker(label: String, code: String, allowAuto: Boolean, pick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }, Modifier.fillMaxWidth()) { Text("$label: ${nameOf(code)}") }
        DropdownMenu(open, { open = false }) {
            val codes = (if (allowAuto) listOf(AUTO) else emptyList()) + MlKitEngine.languages.map { it.code }
            codes.forEach {
                DropdownMenuItem(text = { Text(nameOf(it)) }, onClick = { open = false; pick(it) })
            }
        }
    }
}
