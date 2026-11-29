package com.hungngo.hannomdicts.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hungngo.hannomdicts.data.model.CharacterDetail
import com.hungngo.hannomdicts.data.model.CharacterMeaning
import com.hungngo.hannomdicts.data.model.Decomposition
import com.hungngo.hannomdicts.data.model.StrokeAnimation
import com.hungngo.hannomdicts.data.model.VocabEntry
import com.hungngo.hannomdicts.data.repository.DictionaryRepository
import com.hungngo.hannomdicts.data.repository.SettingsRepository
import com.hungngo.hannomdicts.data.repository.UserDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val dictRepo: DictionaryRepository,
    private val userRepo: UserDataRepository,
    settingsRepo: SettingsRepository,
) : ViewModel() {

    // Settings
    val priorityLang = settingsRepo.priorityLang
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "han_viet")
    val showOnKun = settingsRepo.showOnKun
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val radicalColoring = settingsRepo.radicalColoring
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val strokeSpeed = settingsRepo.strokeSpeed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    // Current character data
    val character = MutableStateFlow<CharacterDetail?>(null)
    val decomposition = MutableStateFlow<Decomposition?>(null)
    val meanings = MutableStateFlow<List<CharacterMeaning>>(emptyList())
    val strokeAnimation = MutableStateFlow<StrokeAnimation?>(null)
    val vocabJa = MutableStateFlow<List<VocabEntry>>(emptyList())
    val vocabZh = MutableStateFlow<List<VocabEntry>>(emptyList())
    val vocabNom = MutableStateFlow<List<VocabEntry>>(emptyList())
    val isBookmarked = MutableStateFlow(false)
    val userNote = MutableStateFlow("")
    val isLoading = MutableStateFlow(true)
    val error = MutableStateFlow<String?>(null)

    fun load(codepoint: Int) {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null
            try {
                character.value = dictRepo.getCharacter(codepoint)
                decomposition.value = dictRepo.getDecomposition(codepoint)
                meanings.value = dictRepo.getMeanings(codepoint)
                strokeAnimation.value = dictRepo.getStrokeAnimation(codepoint, "ja")
                vocabJa.value = dictRepo.getVocabForCharacter(codepoint, "ja")
                vocabZh.value = dictRepo.getVocabForCharacter(codepoint, "zh")
                vocabNom.value = dictRepo.getVocabForCharacter(codepoint, "nom")
                isBookmarked.value = userRepo.isBookmarked(codepoint)
                userNote.value = userRepo.getNote(codepoint) ?: ""
            } catch (e: Exception) {
                error.value = "Lỗi tải dữ liệu: ${e.localizedMessage}"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun toggleBookmark(codepoint: Int) {
        viewModelScope.launch {
            isBookmarked.value = userRepo.toggleBookmark(codepoint)
        }
    }

    fun saveNote(codepoint: Int, text: String) {
        viewModelScope.launch {
            userRepo.upsertNote(codepoint, text)
            userNote.value = text
        }
    }
}
