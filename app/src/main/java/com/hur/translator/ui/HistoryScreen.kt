package com.hur.translator.ui

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.hur.translator.core.History

@Composable
fun HistoryScreen() {
    var search by rememberSaveable { mutableStateOf("") }
    var onlyFavourites by rememberSaveable { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val shown = History.items.filter {
        (!onlyFavourites || it.favourite) &&
            (it.source.contains(search, true) || it.result.contains(search, true))
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), label = { Text("Search") })
        Row {
            TextButton({ onlyFavourites = !onlyFavourites }) {
                Text(if (onlyFavourites) "Show all" else "⭐ Favourites")
            }
            TextButton({
                if (confirm) History.clearKeepingFavourites()
                confirm = !confirm
            }) { Text(if (confirm) "Tap again to clear" else "Clear history") }
        }
        if (shown.isEmpty()) Text("Nothing here yet. Your translations will appear here.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(shown, key = { it.id }) { entry ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("${nameOf(entry.from)} to ${nameOf(entry.to)}", style = MaterialTheme.typography.labelMedium)
                        Text(entry.source)
                        Text(entry.result, style = MaterialTheme.typography.titleLarge)
                        Row {
                            TextButton({ History.toggle(entry) }) { Text(if (entry.favourite) "★ Saved" else "☆ Save") }
                            TextButton({ clipboard.setText(AnnotatedString(entry.result)) }) { Text("Copy") }
                            TextButton({
                                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, entry.result)
                                context.startActivity(Intent.createChooser(send, "Share translation"))
                            }) { Text("Share") }
                            TextButton({ History.delete(entry) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}
