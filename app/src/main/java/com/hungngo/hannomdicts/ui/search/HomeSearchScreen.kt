package com.hungngo.hannomdicts.ui.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hungngo.hannomdicts.R
import com.hungngo.hannomdicts.core.font.FontEngine
import com.hungngo.hannomdicts.data.model.FtsResult
import com.hungngo.hannomdicts.ui.detail.AppFontViewModel
import com.hungngo.hannomdicts.ui.detail.CjkGlyphText

/**
 * Search & discovery home screen.
 *
 * Collapsed: branded header, omnibox and two large quick-action entries.
 * Expanded: recent searches as removable chips, or rich character result cards.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeSearchScreen(
    onCharacterClick: (codepoint: Int) -> Unit,
    onSavedClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
    fontEngine: FontEngine = hiltViewModel<AppFontViewModel>().fontEngine,
) {
    val query by viewModel.query.collectAsState()
    val isActive by viewModel.isActive.collectAsState()
    val results by viewModel.searchResults.collectAsState()
    val history by viewModel.history.collectAsState()

    var showComponentSheet by remember { mutableStateOf(false) }
    var showHandwritingSheet by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            if (!isActive) {
                BrandHeader()
            }

            SearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = query,
                        onQueryChange = viewModel::onQueryChange,
                        onSearch = viewModel::onSearch,
                        expanded = isActive,
                        onExpandedChange = { viewModel.isActive.value = it },
                        placeholder = { Text("Tìm chữ, âm Hán-Việt, Pinyin…") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = "Tìm kiếm")
                        },
                        trailingIcon = {
                            Row {
                                IconButton(onClick = { showComponentSheet = true }) {
                                    Icon(
                                        Icons.Outlined.GridView,
                                        contentDescription = "Tra theo bộ",
                                    )
                                }
                                IconButton(onClick = { showHandwritingSheet = true }) {
                                    Icon(Icons.Outlined.Draw, contentDescription = "Viết tay")
                                }
                            }
                        },
                    )
                },
                expanded = isActive,
                onExpandedChange = { viewModel.isActive.value = it },
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (query.isBlank()) {
                    HistorySection(
                        history = history,
                        onHistoryClick = { viewModel.onQueryChange(it) },
                        onDelete = viewModel::deleteHistory,
                        onClear = viewModel::clearHistory,
                    )
                } else {
                    ResultsSection(
                        results = results,
                        fontEngine = fontEngine,
                        onClick = { result ->
                            viewModel.onResultClick(result)
                            onCharacterClick(result.refId)
                        },
                    )
                }
            }

            if (!isActive) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                ) {
                    Text(
                        text = "Tra cứu nhanh",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        QuickActionCard(
                            icon = Icons.Outlined.GridView,
                            title = "Tra theo bộ",
                            subtitle = "Chọn bộ thủ để lọc chữ",
                            onClick = { showComponentSheet = true },
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionCard(
                            icon = Icons.Outlined.Draw,
                            title = "Viết tay",
                            subtitle = "Vẽ chữ để nhận diện",
                            onClick = { showHandwritingSheet = true },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(20.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FilledTonalButton(
                            onClick = onSavedClick,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Outlined.Bookmark, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Đã lưu")
                        }
                        FilledTonalButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Outlined.Settings, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Cài đặt")
                        }
                    }
                }
            }
        }
    }

    // Bottom sheets
    if (showComponentSheet) {
        ComponentLookupSheet(
            onDismiss = { showComponentSheet = false },
            onCharacterClick = { cp ->
                showComponentSheet = false
                onCharacterClick(cp)
            },
        )
    }

    if (showHandwritingSheet) {
        HandwritingPadSheet(
            onDismiss = { showHandwritingSheet = false },
            onCharacterClick = { cp ->
                showHandwritingSheet = false
                onCharacterClick(cp)
            },
        )
    }
}

@Composable
private fun BrandHeader() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.app_logo_512),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "Hán tự đại từ điển",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Hán · Nhật · Trung · Nôm",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistorySection(
    history: List<com.hungngo.hannomdicts.data.db.user.Search_history>,
    onHistoryClick: (String) -> Unit,
    onDelete: (Long) -> Unit,
    onClear: () -> Unit,
) {
    if (history.isEmpty()) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Chưa có lịch sử tìm kiếm.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.History,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Lịch sử tìm kiếm",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.weight(1f))
            // Explicit contentColor keeps this readable in dark and AMOLED themes.
            TextButton(
                onClick = onClear,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text("Xóa lịch sử tìm kiếm")
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            history.forEach { entry ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = { onHistoryClick(entry.query_text) },
                        label = { Text(entry.query_text) },
                        colors = AssistChipDefaults.assistChipColors(
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            leadingIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.History,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                    IconButton(
                        onClick = { onDelete(entry.id) },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Xóa mục lịch sử này",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsSection(
    results: List<FtsResult>,
    fontEngine: FontEngine,
    onClick: (FtsResult) -> Unit,
) {
    if (results.isEmpty()) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Không tìm thấy chữ phù hợp.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        items(results) { result ->
            SearchResultItem(
                result = result,
                fontEngine = fontEngine,
                onClick = { onClick(result) },
            )
        }
    }
}

@Composable
private fun SearchResultItem(
    result: FtsResult,
    fontEngine: FontEngine,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                CjkGlyphText(
                    glyph = result.primaryText,
                    typeface = fontEngine.cjkTypeface,
                    modifier = Modifier.size(56.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = result.primaryText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (result.readingRaw.isNotBlank()) {
                    Text(
                        text = result.readingRaw,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Text(
                    text = result.meaningRaw.take(100),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
