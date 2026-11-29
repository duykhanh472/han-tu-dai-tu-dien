package com.hungngo.hannomdicts.ui.setup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * First-run setup: the core dictionary is not bundled in the APK, so the user selects
 * core_dict.db from local storage. The file is validated before it is accepted.
 */
@Composable
fun SetupScreen(
    onReady: () -> Unit,
    viewModel: SetupViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.import(uri)
        else viewModel.retry()
    }

    LaunchedEffect(state) {
        if (state is SetupState.Ready) onReady()
    }

    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(48.dp))
            Text(
                text = "Chào mừng đến Hán tự đại từ điển",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Để giữ bộ cài đặt nhẹ gọn, từ điển chính không được đóng gói trong ứng dụng. " +
                    "Hãy tải tệp core_dict.db về thiết bị rồi chọn tệp này ở bước tiếp theo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))

            when (state) {
                SetupState.Importing -> {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Đang kiểm tra và nhập từ điển…", style = MaterialTheme.typography.bodyMedium)
                }
                is SetupState.Error -> {
                    Text(
                        text = (state as SetupState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { pickFile.launch(arrayOf("*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Chọn lại tệp core_dict.db")
                    }
                    TextButton(onClick = viewModel::retry) { Text("Thử lại") }
                }
                SetupState.Ready -> {
                    Text("Đã nhập từ điển. Đang mở ứng dụng…", color = MaterialTheme.colorScheme.primary)
                }
                SetupState.Idle -> {
                    Button(
                        onClick = { pickFile.launch(arrayOf("*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Chọn tệp core_dict.db")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Tệp cần là SQLite hợp lệ, có bảng characters và chỉ mục FTS5.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
