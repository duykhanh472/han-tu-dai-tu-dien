package com.hungngo.hannomdicts.ui

import androidx.lifecycle.ViewModel
import com.hungngo.hannomdicts.data.repository.SettingsRepository
import com.hungngo.hannomdicts.data.setup.CoreDatabaseInstaller
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    coreDatabaseInstaller: CoreDatabaseInstaller,
) : ViewModel() {
    val themeMode = settingsRepository.theme
    /** null while DataStore is loading; gating navigation prevents creating the DB driver early. */
    val coreDbReady = coreDatabaseInstaller.isReady
}
