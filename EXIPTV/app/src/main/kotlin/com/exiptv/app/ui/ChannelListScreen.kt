package com.exiptv.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exiptv.app.LiveViewModel
import com.exiptv.app.PlaybackViewModel
import com.exiptv.core.data.ChannelEntity
import com.exiptv.core.designsystem.ExColors

/**
 * Senderliste nach Gruppen. Per Touch UND D-Pad bedienbar
 * (Fokusrahmen wie in der TV-Navigation). Ein Klick startet die Wiedergabe
 * mit der Gruppe als Zapping-Kontext und oeffnet den Player.
 */
@Composable
fun ChannelListScreen(
    onPlaybackStarted: () -> Unit,
    viewModel: LiveViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel = hiltViewModel(),
) {
    val groups by viewModel.groups.collectAsStateWithLifecycle()

    if (groups.isEmpty()) {
        PlaceholderScreen("Noch keine Sender vorhanden.\nBitte zuerst unter \"Quellen\" eine Playlist importieren.")
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            groups.forEach { group ->
                item(key = "group-${group.title}") {
                    Text(
                        text = "${group.title} (${group.channels.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 4.dp),
                    )
                }
                items(group.channels, key = { it.id }) { channel ->
                    ChannelRow(
                        channel = channel,
                        onClick = {
                            playbackViewModel.playFrom(
                                channels = group.channels,
                                startIndex = group.channels.indexOf(channel),
                            )
                            onPlaybackStarted()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelRow(channel: ChannelEntity, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .onFocusChanged { focused = it.isFocused }
            .border(
                width = 2.dp,
                color = if (focused) ExColors.FocusBorder else Color.Transparent,
                shape = RoundedCornerShape(8.dp),
            )
            .clip(RoundedCornerShape(8.dp))
            .background(if (focused) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        channel.channelNumber?.let { number ->
            Text(
                text = number.toString(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 12.dp),
            )
        }
        Text(text = channel.name, color = MaterialTheme.colorScheme.onBackground)
    }
}
