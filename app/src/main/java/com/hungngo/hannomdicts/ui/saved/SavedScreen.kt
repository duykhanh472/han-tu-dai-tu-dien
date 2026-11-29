package com.hungngo.hannomdicts.ui.saved

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    onCharacterClick: (codepoint: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: SavedViewModel = hiltViewModel(),
) {
    val bookmarks by viewModel.bookmarks.collectAsState(initial = emptyList())
    val history by viewModel.history.collectAsState(initial = emptyList())
    var tab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đã lưu") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Quay lại")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Yêu thích") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Lịch sử") })
            }

            when (tab) {
                0 -> {
                    if (bookmarks.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Chưa có mục yêu thích nào.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        LazyColumn {
                            items(bookmarks) { b ->
                                ListItem(
                                    headlineContent = {
                                        Text(
                                            String(Character.toChars(b.codepoint.toInt())),
                                            style = MaterialTheme.typography.headlineMedium,
                                        )
                                    },
                                    supportingContent = { Text(b.folder_name) },
                                    modifier = Modifier.clickable {
                                        onCharacterClick(b.codepoint.toInt())
                                    },
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (history.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Chưa có lịch sử tìm kiếm.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        LazyColumn {
                            items(history) { h ->
                                ListItem(
                                    headlineContent = { Text(h.query_text) },
                                    modifier = Modifier.clickable {
                                        h.codepoint?.let { onCharacterClick(it.toInt()) }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
