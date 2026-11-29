package com.hungngo.hannomdicts.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hungngo.hannomdicts.data.model.FtsResult
import com.hungngo.hannomdicts.data.model.Lang
import com.hungngo.hannomdicts.data.repository.DictionaryRepository
import com.hungngo.hannomdicts.data.repository.SettingsRepository
import com.hungngo.hannomdicts.data.repository.UserDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val dictRepo: DictionaryRepository,
    private val userRepo: UserDataRepository,
    settingsRepo: SettingsRepository,
) : ViewModel() {

    val query = MutableStateFlow("")
    val isActive = MutableStateFlow(false)

    @OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<FtsResult>> = combine(
        query.debounce(200),
        settingsRepo.priorityLang,
    ) { q, lang -> q to lang }
        .flatMapLatest { (q, lang) ->
            flow {
                emit(
                    if (q.isBlank()) {
                        emptyList()
                    } else {
                        dictRepo.search(q, japaneseOnly = lang == Lang.JA)
                    }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history = userRepo.getSearchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChange(q: String) { query.value = q }

    fun onSearch(q: String) {
        query.value = q
        viewModelScope.launch {
            if (q.isNotBlank()) userRepo.insertSearchHistory(q)
        }
    }

    fun onResultClick(result: FtsResult) {
        viewModelScope.launch {
            userRepo.insertSearchHistory(result.primaryText, result.refId)
        }
    }

    fun deleteHistory(id: Long) = viewModelScope.launch { userRepo.deleteHistoryEntry(id) }

    fun clearHistory() = viewModelScope.launch { userRepo.clearHistory() }
}
