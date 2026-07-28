package com.exiptv.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiptv.core.data.SourceEntity
import com.exiptv.core.data.SourceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SourcesMessage(val text: String, val isError: Boolean)

@HiltViewModel
class SourcesViewModel @Inject constructor(
    private val repository: SourceRepository,
) : ViewModel() {

    val sources: StateFlow<List<SourceEntity>> = repository.sources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _message = MutableStateFlow<SourcesMessage?>(null)
    val message: StateFlow<SourcesMessage?> = _message.asStateFlow()

    fun addUrl(name: String, url: String) = runGuarded {
        val id = repository.addUrlSource(name.ifBlank { url }, url)
        val count = repository.importSource(id)
        _message.value = SourcesMessage("Import abgeschlossen: $count Sender", isError = false)
    }

    fun addXtream(name: String, portal: String, user: String, password: String) = runGuarded {
        val id = repository.addXtreamSource(name.ifBlank { portal }, portal, user, password)
        val count = repository.importSource(id)
        _message.value = SourcesMessage("Xtream-Import abgeschlossen: $count Sender", isError = false)
    }

    fun addText(name: String, text: String) = runGuarded {
        val id = repository.addTextSource(name.ifBlank { "Eingefuegte Playlist" }, text)
        val count = repository.importSource(id)
        _message.value = SourcesMessage("Import abgeschlossen: $count Sender", isError = false)
    }

    fun addFile(name: String, documentUri: String) = runGuarded {
        val id = repository.addFileSource(name.ifBlank { "Playlist-Datei" }, documentUri)
        val count = repository.importSource(id)
        _message.value = SourcesMessage("Datei-Import abgeschlossen: $count Sender", isError = false)
    }

    fun reimport(id: Long) = runGuarded {
        val count = repository.importSource(id)
        _message.value = SourcesMessage("Aktualisiert: $count Sender", isError = false)
    }

    fun delete(id: Long) = runGuarded {
        repository.deleteSource(id)
        _message.value = SourcesMessage("Quelle geloescht", isError = false)
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun runGuarded(block: suspend () -> Unit) {
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            try {
                block()
            } catch (e: Exception) {
                _message.value = SourcesMessage(e.message ?: "Unbekannter Fehler", isError = true)
            } finally {
                _busy.value = false
            }
        }
    }
}
