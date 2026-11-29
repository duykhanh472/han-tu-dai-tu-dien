package com.hungngo.hannomdicts.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttributionScreen(
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bản quyền & Giấy phép") },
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
            Text(
                text = "Ứng dụng Từ Điển Hán Nôm được xây dựng dựa trên các nguồn dữ liệu học thuật mở và các phông chữ tự do.",
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(16.dp))

            AttributionItem(
                name = "Unihan Database",
                author = "Unicode Consortium",
                license = "Unicode License Agreement",
                desc = "Cung cấp mã Unicode, biến thể chữ, bộ thủ Khang Hy, số nét và âm đọc chuẩn.",
            )

            AttributionItem(
                name = "KanjiVG",
                author = "Ulrich Apel & contributors",
                license = "Creative Commons Attribution-Share Alike 3.0",
                desc = "Dữ liệu thứ tự nét dạng vector SVG cho chữ Hán tiếng Nhật (Kanji).",
            )

            AttributionItem(
                name = "AnimCJK & Make Me a Hanzi",
                author = "François Mizess & Shaun O'Brien",
                license = "Arphic Public License / Open Database License (ODbL)",
                desc = "Dữ liệu thứ tự nét, tọa độ trung tâm và chữ Hán giản thể/phồn thể.",
            )

            AttributionItem(
                name = "Make Me a Chữ Nôm",
                author = "Ngô Kiên Cường & chunom.org",
                license = "Creative Commons BY-SA 4.0",
                desc = "Tọa độ nét và dữ liệu nét chữ Nôm lịch sử Việt Nam.",
            )

            AttributionItem(
                name = "KanjiDictVN & Từ điển Thiều Chửu",
                author = "Cụ Thiều Chửu, Trần Văn Chánh & cộng đồng mã nguồn mở",
                license = "Open Educational / Public Domain",
                desc = "Giải nghĩa Hán-Việt cổ điển, âm Hán Việt và các bài chú nghĩa sâu sắc.",
            )

            AttributionItem(
                name = "CC-CEDICT",
                author = "MDBG",
                license = "Creative Commons Attribution-ShareAlike 4.0",
                desc = "Từ điển đối chiếu Hán - Anh, chuyển đổi Giản thể - Phồn thể.",
            )

            AttributionItem(
                name = "Rime Nôm Việt",
                author = "Trần Trọng Dương & nhóm Rime Nôm",
                license = "GPLv3 / CC-BY-SA",
                desc = "Dữ liệu phiên âm và bảng từ vựng chữ Nôm qua mã gõ Telex.",
            )

            AttributionItem(
                name = "cjkvi-ids",
                author = "CJKVI Open Source Project",
                license = "GPLv2 (Xử lý offline trong Python ETL, không nhúng mã vào ứng dụng Android)",
                desc = "Cây phân tích cấu tạo chữ Hán (Ideographic Description Sequences).",
            )

            Divider(Modifier.padding(vertical = 12.dp))

            Text("Phông chữ sử dụng", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            AttributionItem(
                name = "NomNaTong-Regular",
                author = "Hội Bảo tồn Di sản Chữ Nôm (Vietnamese Nôm Preservation Foundation)",
                license = "SIL Open Font License 1.1",
                desc = "Phông chữ chuẩn mực cho chữ Nôm Việt Nam.",
            )

            AttributionItem(
                name = "Noto Serif CJK / JP",
                author = "Google Inc. & Adobe Systems Inc.",
                license = "SIL Open Font License 1.1",
                desc = "Phông chữ Serif chất lượng cao cho Kanji và Hanzi.",
            )

            AttributionItem(
                name = "Klee One",
                author = "Fontworks Inc.",
                license = "SIL Open Font License 1.1",
                desc = "Phông chữ phong cách bút chì/bút lông thanh thoát cho tiếng Nhật.",
            )

            AttributionItem(
                name = "BabelStone Han",
                author = "Andrew West",
                license = "BabelStone Font License (Free for all uses)",
                desc = "Phông chữ bao phủ toàn diện các phần mở rộng CJK Ext A-F trong gói mở rộng.",
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun AttributionItem(
    name: String,
    author: String,
    license: String,
    desc: String,
) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text(name, style = MaterialTheme.typography.titleSmall)
        Text("Tác giả: $author", style = MaterialTheme.typography.bodySmall)
        Text("Giấy phép: $license", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(2.dp))
        Text(desc, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
