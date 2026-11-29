package com.hungngo.hannomdicts.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hungngo.hannomdicts.data.db.RareDatabaseProvider
import com.hungngo.hannomdicts.data.pack.PackImporter
import com.hungngo.hannomdicts.data.repository.SettingsRepository
import com.hungngo.hannomdicts.data.setup.CoreDatabaseInstaller
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val packImporter: PackImporter,
    private val coreDatabaseInstaller: CoreDatabaseInstaller,
    rareDbProvider: RareDatabaseProvider,
) : ViewModel() {

    val priorityLang: StateFlow<String> = settingsRepo.priorityLang
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "han_viet")
    val showOnKun: StateFlow<Boolean> = settingsRepo.showOnKun
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val radicalColoring: StateFlow<Boolean> = settingsRepo.radicalColoring
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val strokeSpeed: StateFlow<Float> = settingsRepo.strokeSpeed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)
    val theme: StateFlow<String> = settingsRepo.theme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "system")

    val isPackInstalled: StateFlow<Boolean> = rareDbProvider.isInstalled

    private val _importState = MutableStateFlow<PackImporter.ImportState>(PackImporter.ImportState.Idle)
    val importState: StateFlow<PackImporter.ImportState> = _importState.asStateFlow()

    fun setPriorityLang(lang: String) = viewModelScope.launch { settingsRepo.setPriorityLang(lang) }
    fun setShowOnKun(enabled: Boolean) = viewModelScope.launch { settingsRepo.setShowOnKun(enabled) }
    fun setRadicalColoring(enabled: Boolean) = viewModelScope.launch { settingsRepo.setRadicalColoring(enabled) }
    fun setStrokeSpeed(speed: Float) = viewModelScope.launch { settingsRepo.setStrokeSpeed(speed) }
    fun setTheme(theme: String) = viewModelScope.launch { settingsRepo.setTheme(theme) }

    fun importPack(uri: Uri) {
        viewModelScope.launch {
            packImporter.importPack(uri).collect { _importState.value = it }
        }
    }

    fun removePack() {
        packImporter.removePack()
        _importState.value = PackImporter.ImportState.Idle
    }

    fun resetImportState() {
        _importState.value = PackImporter.ImportState.Idle
    }

    /** Return to the first-run import screen to select a different core dictionary file. */
    fun resetCoreDatabase() {
        viewModelScope.launch { coreDatabaseInstaller.reset() }
    }
}
