package com.hungngo.hannomdicts.ui.setup

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hungngo.hannomdicts.data.setup.CoreDatabaseInstaller
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SetupState {
    data object Idle : SetupState
    data object Importing : SetupState
    data object Ready : SetupState
    data class Error(val message: String) : SetupState
}

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val installer: CoreDatabaseInstaller,
) : ViewModel() {

    private val _state = MutableStateFlow<SetupState>(SetupState.Idle)
    val state: StateFlow<SetupState> = _state.asStateFlow()

    fun import(uri: Uri) {
        viewModelScope.launch {
            _state.value = SetupState.Importing
            _state.value = installer.import(uri).fold(
                onSuccess = { SetupState.Ready },
                onFailure = { SetupState.Error(it.message ?: "Lỗi không xác định khi nhập từ điển.") },
            )
        }
    }

    fun retry() {
        _state.value = SetupState.Idle
    }
}
