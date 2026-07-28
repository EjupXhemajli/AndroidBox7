package com.exiptv.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiptv.core.data.ChannelEntity
import com.exiptv.core.data.SourceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ChannelGroup(val title: String, val channels: List<ChannelEntity>)

@HiltViewModel
class LiveViewModel @Inject constructor(
    repository: SourceRepository,
) : ViewModel() {

    val groups: StateFlow<List<ChannelGroup>> = repository.channels
        .map { channels ->
            channels
                .groupBy { it.groupTitle ?: "Ohne Gruppe" }
                .map { (title, list) -> ChannelGroup(title, list) }
                .sortedBy { it.title.lowercase() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
