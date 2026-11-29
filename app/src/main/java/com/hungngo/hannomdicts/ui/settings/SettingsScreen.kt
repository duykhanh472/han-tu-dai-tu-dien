package com.hungngo.hannomdicts.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hungngo.hannomdicts.data.model.Lang
import com.hungngo.hannomdicts.data.pack.PackImporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onAttributionClick: () -> Unit,
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val priorityLang by viewModel.priorityLang.collectAsState()
    val showOnKun by viewModel.showOnKun.collectAsState()
    val radicalColoring by viewModel.radicalColoring.collectAsState()
    val strokeSpeed by viewModel.strokeSpeed.collectAsState()
    val theme by viewModel.theme.collectAsState()
    val isPackInstalled by viewModel.isPackInstalled.collectAsState()
    val importState by viewModel.importState.collectAsState()

    val pickPack = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importPack(uri)
        else viewModel.resetImportState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cài đặt") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Quay lại")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            // =================================================================
            // 1. Priority Language
            // =================================================================
            Text(
                text = "Ngôn ngữ học trọng tâm",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Tab ngữ cảnh tương ứng sẽ được mở mặc định khi tra chữ.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))

            val languages = listOf(
                Lang.HAN_VIET to "Hán-Việt / Hán cổ",
                Lang.JA to "Tiếng Nhật (Kanji)",
                Lang.ZH to "Tiếng Trung (Hanzi)",
                Lang.NOM to "Chữ Nôm",
            )

            languages.forEach { (code, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setPriorityLang(code) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = priorityLang == code,
                        onClick = { viewModel.setPriorityLang(code) },
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = label, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Divider(Modifier.padding(vertical = 16.dp))

            // =================================================================
            // 2. Display & Pedagogical Options
            // =================================================================
            Text(
                text = "Hiển thị & Sư phạm",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Hiện âm On/Kun Tiếng Nhật", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Mặc định ẩn để tập trung vào nghĩa và ngữ cảnh từ vựng.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = showOnKun,
                    onCheckedChange = { viewModel.setShowOnKun(it) },
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Tô màu bộ thủ khi chạy nét", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Phân biệt các thành phần nét theo màu sắc để dễ ghi nhớ.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = radicalColoring,
                    onCheckedChange = { viewModel.setRadicalColoring(it) },
                )
            }

            Spacer(Modifier.height(12.dp))

            Text("Tốc độ chạy nét", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(0.5f to "0.5x", 1.0f to "1.0x (chuẩn)", 1.5f to "1.5x").forEach { (speed, label) ->
                    FilterChip(
                        selected = strokeSpeed == speed,
                        onClick = { viewModel.setStrokeSpeed(speed) },
                        label = { Text(label) },
                    )
                }
            }

            Divider(Modifier.padding(vertical = 16.dp))

            // =================================================================
            // 3. Theme
            // =================================================================
            Text(
                text = "Giao diện",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))

            val themes = listOf(
                "system" to "Theo hệ thống",
                "light" to "Sáng (Giấy Dó)",
                "dark" to "Tối (Mực Tàu)",
                "amoled" to "Đen tuyệt đối (AMOLED)",
            )

            themes.forEach { (code, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setTheme(code) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = theme == code,
                        onClick = { viewModel.setTheme(code) },
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = label, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Divider(Modifier.padding(vertical = 16.dp))

            // =================================================================
            // 4. Expansion Pack Manager (~28,000 Rare CJK / Nôm)
            // =================================================================
            Text(
                text = "Gói mở rộng chữ hiếm",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Bổ sung ~28.000 chữ CJK Extensions và chữ Nôm hiếm cùng phông chữ đầy đủ.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isPackInstalled) Icons.Outlined.CheckCircle else Icons.Outlined.CloudDownload,
                            contentDescription = null,
                            tint = if (isPackInstalled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isPackInstalled) "Đã cài đặt gói mở rộng" else "Chưa cài đặt",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = if (isPackInstalled) "Đầy đủ ~40.000 chữ (Core + Rare)" else "Đang dùng gói cơ bản (~12.000 chữ)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    when (val state = importState) {
                        is PackImporter.ImportState.Reading -> {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Text("Đang đọc tệp gói…", style = MaterialTheme.typography.bodySmall)
                        }
                        is PackImporter.ImportState.Verifying -> {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Text("Đang kiểm tra tính toàn vẹn (SHA-256)…", style = MaterialTheme.typography.bodySmall)
                        }
                        is PackImporter.ImportState.Extracting -> {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Text("Đang giải nén và nạp dữ liệu…", style = MaterialTheme.typography.bodySmall)
                        }
                        is PackImporter.ImportState.Complete -> {
                            Spacer(Modifier.height(8.dp))
                            Text("Cài đặt gói mở rộng thành công!", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary)
                        }
                        is PackImporter.ImportState.Error -> {
                            Spacer(Modifier.height(8.dp))
                            Text("Lỗi: ${state.message}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error)
                        }
                        PackImporter.ImportState.Idle -> { /* Nothing */ }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        if (isPackInstalled) {
                            TextButton(onClick = { pickPack.launch(arrayOf("application/zip", "*/*")) }) {
                                Text("Thay gói")
                            }
                            OutlinedButton(
                                onClick = { viewModel.removePack() },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Gỡ bỏ để giải phóng bộ nhớ")
                            }
                        } else {
                            val isBusy = importState is PackImporter.ImportState.Reading ||
                                    importState is PackImporter.ImportState.Verifying ||
                                    importState is PackImporter.ImportState.Extracting
                            Button(
                                onClick = { pickPack.launch(arrayOf("application/zip", "*/*")) },
                                enabled = !isBusy,
                            ) {
                                Icon(Icons.Outlined.CloudDownload, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isBusy) "Đang xử lý…" else "Chọn tệp gói mở rộng")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Gói mở rộng được tải về thiết bị rồi chọn tại đây; ứng dụng không tải qua mạng.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(16.dp))
            TextButton(onClick = viewModel::resetCoreDatabase) {
                Text("Thay đổi tệp từ điển chính")
            }

            Divider(Modifier.padding(vertical = 16.dp))

            // =================================================================
            // 5. Open Source Licenses & About
            // =================================================================
            ListItem(
                headlineContent = { Text("Bản quyền & Giấy phép dữ liệu") },
                supportingContent = { Text("Unihan, KanjiVG, AnimCJK, MakeMeAHanzi, Thiều Chửu, NomNaTong…") },
                leadingContent = { Icon(Icons.Outlined.Info, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onAttributionClick),
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}
