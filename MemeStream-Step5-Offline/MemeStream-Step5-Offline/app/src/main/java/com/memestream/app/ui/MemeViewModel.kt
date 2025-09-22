package com.memestream.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memestream.app.data.ServiceLocator
import com.memestream.app.data.model.Meme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiState(
    val memes: List<Meme> = emptyList(),
    val isSyncing: Boolean = false
)

class MemeViewModel : ViewModel() {
    private val repo = ServiceLocator.repository
    private val syncing = MutableStateFlow(false)

    val uiState: StateFlow<UiState> = repo.memes
        .combine(syncing) { list, loading -> UiState(list, loading) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState())

    init {
        repo.autoSync(viewModelScope)
        viewModelScope.launch {
            refresh()
        }
    }

    suspend fun refresh() {
        syncing.value = true
        try {
            repo.refreshFromRemote()
            repo.syncPending()
        } finally {
            syncing.value = false
        }
    }

    fun addLocalMeme(caption: String, imageUrl: String, userId: String) {
        viewModelScope.launch {
            repo.createLocalMeme(caption, imageUrl, userId)
        }
    }
}