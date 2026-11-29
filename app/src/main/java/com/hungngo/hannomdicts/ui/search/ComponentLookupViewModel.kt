package com.hungngo.hannomdicts.ui.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hungngo.hannomdicts.data.model.Lang
import com.hungngo.hannomdicts.data.repository.DictionaryRepository
import com.hungngo.hannomdicts.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ComponentLookupViewModel @Inject constructor(
    private val dictRepo: DictionaryRepository,
    settingsRepo: SettingsRepository,
) : ViewModel() {

    val results = mutableStateListOf<Int>()

    /** Follows the priority language so radical lookup can hide non-Japanese characters. */
    // Eagerly: the sheet does not collect this flow, but filtering must use the
    // saved preference rather than the default value.
    val priorityLang: StateFlow<String> = settingsRepo.priorityLang
        .stateIn(viewModelScope, SharingStarted.Eagerly, "han_viet")

    fun filterByComponents(components: List<Int>) {
        viewModelScope.launch {
            val hits = dictRepo.filterByComponents(
                componentCodepoints = components.map { it.toLong() },
                japaneseOnly = priorityLang.value == Lang.JA,
            )
            results.clear()
            results.addAll(hits)
        }
    }
}
