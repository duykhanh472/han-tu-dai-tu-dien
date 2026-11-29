package com.hungngo.hannomdicts.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hungngo.hannomdicts.data.repository.UserDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val userRepo: UserDataRepository,
) : ViewModel() {

    val bookmarks = userRepo.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history = userRepo.getSearchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun removeBookmark(codepoint: Int) {
        viewModelScope.launch {
            userRepo.removeBookmark(codepoint)
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch {
            userRepo.deleteHistoryEntry(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            userRepo.clearHistory()
        }
    }
}
