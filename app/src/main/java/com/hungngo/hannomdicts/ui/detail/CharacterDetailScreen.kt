package com.hungngo.hannomdicts.ui.detail

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hungngo.hannomdicts.core.font.FontEngine
import com.hungngo.hannomdicts.ui.detail.components.AnatomySection
import com.hungngo.hannomdicts.ui.detail.components.LanguageContextTabs
import com.hungngo.hannomdicts.ui.detail.components.StrokeAnimatorCanvas

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CharacterDetailScreen(
    codepoint: Int,
    onNavigateToCharacter: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
    fontEngine: FontEngine = androidx.hilt.navigation.compose.hiltViewModel<AppFontViewModel>().fontEngine,
) {
    LaunchedEffect(codepoint) { viewModel.load(codepoint) }

    val character by viewModel.character.collectAsState()
    val decomposition by viewModel.decomposition.collectAsState()
    val meanings by viewModel.meanings.collectAsState()
    val strokeAnim by viewModel.strokeAnimation.collectAsState()
    val vocabJa by viewModel.vocabJa.collectAsState()
    val vocabZh by viewModel.vocabZh.collectAsState()
    val vocabNom by viewModel.vocabNom.collectAsState()
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    val userNote by viewModel.userNote.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val priorityLang by viewModel.priorityLang.collectAsState()
    val showOnKun by viewModel.showOnKun.collectAsState()
    val radicalColoring by viewModel.radicalColoring.collectAsState()
    val strokeSpeed by viewModel.strokeSpeed.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleBookmark(codepoint) }) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Bỏ lưu" else "Lưu",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary
                                   else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        if (isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val preferredTypeface = fontEngine.typefaceFor(priorityLang)

        val char = character ?: run {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                Text("Không tìm thấy chữ này.")
            }
            return@Scaffold
        }


        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
        ) {
            // ================================================================
            // Header: Large glyph + readings + metadata badges
            // ================================================================
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Large glyph rendered with CJK typeface
                CjkGlyphText(
                    glyph = char.glyph,
                    typeface = preferredTypeface,
                    modifier = Modifier.size(120.dp),
                )

                Spacer(Modifier.height(8.dp))

                // Primary Hán-Việt reading
                Text(
                    text = char.hanViet.split(",").firstOrNull()?.trim() ?: "",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                // Metadata chips
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("${char.strokeCount} nét") },
                    )
                    char.kangxiRadical?.let { rad ->
                        SuggestionChip(onClick = {}, label = { Text("Bộ $rad") })
                    }
                    char.jlpt?.let { n ->
                        SuggestionChip(onClick = {}, label = { Text("JLPT N${6-n}") })
                    }
                    char.hsk?.let { h ->
                        SuggestionChip(onClick = {}, label = { Text("HSK $h") })
                    }
                }
            }

            // ================================================================
            // Stroke Order Animator
            // ================================================================
            StrokeAnimatorCanvas(
                strokeAnimation = strokeAnim,
                radicalColoring = radicalColoring,
                speedMultiplier = strokeSpeed,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )

            Spacer(Modifier.height(16.dp))

            // ================================================================
            // IDS Anatomy Section
            // ================================================================
            decomposition?.let { decomp ->
                AnatomySection(
                    decomposition = decomp,
                    userNote = userNote,
                    onComponentClick = onNavigateToCharacter,
                    onNoteSave = { text -> viewModel.saveNote(codepoint, text) },
                    fontEngine = fontEngine,
                    typeface = preferredTypeface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
            }

            Spacer(Modifier.height(16.dp))

            // ================================================================
            // Language Context Tabs
            // ================================================================
            LanguageContextTabs(
                meanings = meanings,
                vocabJa = vocabJa,
                vocabZh = vocabZh,
                vocabNom = vocabNom,
                priorityLang = priorityLang,
                showOnKun = showOnKun,
                fontEngine = fontEngine,
                onCharacterClick = onNavigateToCharacter,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

// Helper ViewModel to inject FontEngine into Composable
@dagger.hilt.android.lifecycle.HiltViewModel
class AppFontViewModel @javax.inject.Inject constructor(
    val fontEngine: FontEngine,
) : androidx.lifecycle.ViewModel()
