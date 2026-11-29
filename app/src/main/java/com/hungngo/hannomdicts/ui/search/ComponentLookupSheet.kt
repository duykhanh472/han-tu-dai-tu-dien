package com.hungngo.hannomdicts.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hungngo.hannomdicts.data.model.Lang
import kotlinx.coroutines.launch

/**
 * ComponentLookupSheet — Bottom sheet showing 214 Kangxi radicals grouped by stroke count.
 * User can tap multiple radicals to narrow down characters using INTERSECT query.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ComponentLookupSheet(
    onDismiss: () -> Unit,
    onCharacterClick: (codepoint: Int) -> Unit,
    viewModel: ComponentLookupViewModel = hiltViewModel(),
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val selectedComponents = remember { mutableStateListOf<Int>() }
    val priorityLang by viewModel.priorityLang.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text("Tra theo bộ thủ", style = MaterialTheme.typography.headlineSmall)
            if (priorityLang == Lang.JA) {
                Text(
                    text = "Chỉ hiện chữ có trong tiếng Nhật",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Kangxi radicals grouped by stroke count 1–17+
            KANGXI_RADICALS_BY_STROKES.forEach { (strokeCount, radicals) ->
                Text(
                    text = "$strokeCount nét",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    radicals.forEach { radical ->
                        val cp = radical.codePointAt(0)
                        val selected = selectedComponents.contains(cp)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) selectedComponents.remove(cp)
                                else selectedComponents.add(cp)
                                // Trigger search
                                if (selectedComponents.isNotEmpty()) {
                                    viewModel.filterByComponents(selectedComponents.toList())
                                }
                            },
                            label = { Text(radical, style = MaterialTheme.typography.headlineSmall) },
                        )
                    }
                }
            }

            // Results
            if (viewModel.results.isNotEmpty()) {
                Text(
                    "Kết quả",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    viewModel.results.forEach { cp ->
                        Text(
                            text = String(Character.toChars(cp)),
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier
                                .padding(4.dp)
                                .clickable { onCharacterClick(cp) },
                        )
                    }
                }
            }
        }
    }
}

// Kangxi 214 radicals, grouped by stroke count (1–17)
val KANGXI_RADICALS_BY_STROKES: Map<Int, List<String>> = mapOf(
    1 to listOf("一", "丨", "丶", "丿", "乙", "亅"),
    2 to listOf("二", "亠", "人", "儿", "入", "八", "冂", "冖", "冫", "几", "凵", "刀", "力", "勹", "匕", "匚", "匸", "十", "卜", "卩", "厂", "厶", "又"),
    3 to listOf("口", "囗", "土", "士", "夂", "夊", "夕", "大", "女", "子", "宀", "寸", "小", "尢", "尸", "屮", "山", "巛", "工", "己", "巾", "干", "幺", "广", "廴", "廾", "弋", "弓", "彐", "彡", "彳"),
    4 to listOf("心", "戈", "戶", "手", "支", "攴", "文", "斗", "斤", "方", "无", "日", "曰", "月", "木", "欠", "止", "歹", "殳", "毋", "比", "毛", "氏", "气", "水", "火", "爪", "父", "爻", "爿", "片", "牙", "牛", "犬"),
    5 to listOf("玄", "玉", "瓜", "瓦", "甘", "生", "用", "田", "疋", "疒", "癶", "白", "皮", "皿", "目", "矛", "矢", "石", "示", "禸", "禾", "穴", "立"),
    6 to listOf("竹", "米", "糸", "缶", "网", "羊", "羽", "老", "而", "耒", "耳", "聿", "肉", "臣", "自", "至", "臼", "舌", "舛", "舟", "艮", "色", "艸", "虍", "虫", "血", "行", "衣", "襾"),
    7 to listOf("見", "角", "言", "谷", "豆", "豕", "豸", "貝", "赤", "走", "足", "身", "車", "辛", "辰", "辵", "邑", "酉", "釆", "里"),
    8 to listOf("金", "長", "門", "阜", "隶", "隹", "雨", "青", "非"),
    9 to listOf("面", "革", "韋", "韭", "音", "頁", "風", "飛", "食", "首", "香"),
    10 to listOf("馬", "骨", "高", "髟", "鬥", "鬯", "鬲", "鬼"),
    11 to listOf("魚", "鳥", "鹵", "鹿", "麥", "麻"),
    12 to listOf("黃", "黍", "黑", "黹"),
    13 to listOf("黽", "鼎", "鼓", "鼠"),
    14 to listOf("鼻", "齊"),
    15 to listOf("齒"),
    16 to listOf("龍", "龜"),
    17 to listOf("龠"),
)
