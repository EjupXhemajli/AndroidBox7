package com.exiptv.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.exiptv.core.designsystem.ExColors
import java.io.File

/**
 * Einfacher, vollstaendig D-Pad-bedienbarer Dateibrowser fuer Geraete ohne
 * Systemdateiauswahl (Fire TV, viele TV-Boxen). Zeigt Ordner und
 * .m3u/.m3u8-Dateien; auf Android 12 und aelter wird die Leseberechtigung
 * zur Laufzeit angefragt.
 */
@Composable
fun FileBrowserDialog(
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var permissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT >= 33 ||
                context.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> permissionGranted = granted }

    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    @Suppress("DEPRECATION")
    val startDir = remember { Environment.getExternalStorageDirectory() ?: File("/storage") }
    var currentDir by remember { mutableStateOf(startDir) }

    val entries = remember(currentDir, permissionGranted) {
        (currentDir.listFiles() ?: emptyArray())
            .filter { it.isDirectory || it.isPlaylistFile() }
            .sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
        },
        title = { Text("Playlist-Datei waehlen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = currentDir.absolutePath,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!permissionGranted) {
                    Text(
                        text = "Ohne Speicherberechtigung koennen keine Dateien angezeigt werden.",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    if (currentDir.parentFile != null && currentDir != startDir.parentFile) {
                        item(key = "..") {
                            BrowserRow(label = ".. (uebergeordneter Ordner)") {
                                currentDir.parentFile?.let { currentDir = it }
                            }
                        }
                    }
                    items(entries, key = { it.absolutePath }) { file ->
                        BrowserRow(
                            label = if (file.isDirectory) "[Ordner] ${file.name}" else file.name,
                        ) {
                            if (file.isDirectory) currentDir = file else onPick(file.absolutePath)
                        }
                    }
                    if (entries.isEmpty() && permissionGranted) {
                        item(key = "leer") {
                            Text(
                                text = "Keine Ordner oder .m3u-Dateien in diesem Verzeichnis.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(8.dp),
                            )
                        }
                    }
                }
            }
        },
    )
}

private fun File.isPlaylistFile(): Boolean {
    val lower = name.lowercase()
    return lower.endsWith(".m3u") || lower.endsWith(".m3u8")
}

@Composable
private fun BrowserRow(label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .border(
                width = 2.dp,
                color = if (focused) ExColors.FocusBorder else Color.Transparent,
                shape = RoundedCornerShape(6.dp),
            )
            .clip(RoundedCornerShape(6.dp))
            .background(if (focused) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(label, color = MaterialTheme.colorScheme.onBackground)
    }
}
