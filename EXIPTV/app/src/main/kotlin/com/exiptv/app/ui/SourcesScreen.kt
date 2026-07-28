package com.exiptv.app.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exiptv.app.SourcesViewModel
import com.exiptv.core.data.SourceEntity
import com.exiptv.core.data.SourceStatus
import com.exiptv.core.data.SourceType

private enum class AddMode(val label: String) {
    URL("URL"),
    XTREAM("Xtream"),
    TEXT("Text"),
    FILE("Datei"),
}

/** Einstellungen der Wiedergabequellen: anlegen, importieren, aktualisieren, loeschen. */
@Composable
fun SourcesScreen(viewModel: SourcesViewModel = hiltViewModel()) {
    val sources by viewModel.sources.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Quellen",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.padding(horizontal = 8.dp))
                if (busy) CircularProgressIndicator(modifier = Modifier.height(20.dp))
            }
        }

        message?.let { current ->
            item {
                Text(
                    text = current.text,
                    color = if (current.isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                )
            }
        }

        items(sources, key = { it.id }) { source ->
            SourceCard(
                source = source,
                busy = busy,
                onReimport = { viewModel.reimport(source.id) },
                onDelete = { viewModel.delete(source.id) },
            )
        }

        item { AddSourceSection(viewModel = viewModel, busy = busy) }
    }
}

@Composable
private fun SourceCard(
    source: SourceEntity,
    busy: Boolean,
    onReimport: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(source.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${source.type.germanLabel()} - ${source.statusLine()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (source.status == SourceStatus.ERROR) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            IconButton(onClick = onReimport, enabled = !busy) {
                Icon(Icons.Filled.Refresh, contentDescription = "Aktualisieren")
            }
            IconButton(onClick = onDelete, enabled = !busy) {
                Icon(Icons.Filled.Delete, contentDescription = "Loeschen")
            }
        }
    }
}

private fun SourceType.germanLabel(): String = when (this) {
    SourceType.M3U_URL -> "M3U-URL"
    SourceType.M3U_FILE -> "M3U-Datei"
    SourceType.M3U_TEXT -> "Eingefuegter Text"
    SourceType.XTREAM -> "Xtream"
}

private fun SourceEntity.statusLine(): String = when (status) {
    SourceStatus.NEW -> "Noch nicht importiert"
    SourceStatus.IMPORTING -> "Import laeuft"
    SourceStatus.OK -> "$channelCount Sender"
    SourceStatus.ERROR -> "Fehler: ${errorMessage ?: "unbekannt"}"
}

@Composable
private fun AddSourceSection(viewModel: SourcesViewModel, busy: Boolean) {
    var mode by rememberSaveable { mutableStateOf(AddMode.URL) }
    var name by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    var portal by rememberSaveable { mutableStateOf("") }
    var user by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var text by rememberSaveable { mutableStateOf("") }
    var showBrowser by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            // Dauerhafte Leseberechtigung sichern, damit spaetere Aktualisierungen funktionieren.
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.addFile(name, uri.toString())
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Neue Quelle hinzufuegen", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AddMode.entries.forEach { candidate ->
                    FilterChip(
                        selected = mode == candidate,
                        onClick = { mode = candidate },
                        label = { Text(candidate.label) },
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            when (mode) {
                AddMode.URL -> {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("M3U- oder get.php-URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { viewModel.addUrl(name, url) },
                        enabled = !busy && url.isNotBlank(),
                    ) { Text("Hinzufuegen und importieren") }
                }

                AddMode.XTREAM -> {
                    OutlinedTextField(
                        value = portal,
                        onValueChange = { portal = it },
                        label = { Text("Portal-URL (http://server:port)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = user,
                        onValueChange = { user = it },
                        label = { Text("Benutzername") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Passwort") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { viewModel.addXtream(name, portal, user, password) },
                        enabled = !busy && portal.isNotBlank() && user.isNotBlank() && password.isNotBlank(),
                    ) { Text("Anmelden und importieren") }
                }

                AddMode.TEXT -> {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("M3U-Inhalt einfuegen") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { viewModel.addText(name, text) },
                        enabled = !busy && text.isNotBlank(),
                    ) { Text("Hinzufuegen und importieren") }
                }

                AddMode.FILE -> {
                    Text(
                        text = "Systemdateiauswahl (empfohlen) oder eingebauter Browser " +
                            "fuer TV-Geraete ohne eigene Dateiauswahl.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { filePicker.launch(arrayOf("*/*")) },
                            enabled = !busy,
                        ) { Text("Datei auswaehlen") }
                        OutlinedButton(
                            onClick = { showBrowser = true },
                            enabled = !busy,
                        ) { Text("Geraetespeicher durchsuchen") }
                    }
                    if (showBrowser) {
                        FileBrowserDialog(
                            onPick = { path ->
                                showBrowser = false
                                viewModel.addFile(name, path)
                            },
                            onDismiss = { showBrowser = false },
                        )
                    }
                }
            }
        }
    }
}
