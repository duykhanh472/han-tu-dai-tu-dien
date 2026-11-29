package com.hungngo.hannomdicts.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hungngo.hannomdicts.ui.detail.CharacterDetailScreen
import com.hungngo.hannomdicts.ui.saved.SavedScreen
import com.hungngo.hannomdicts.ui.search.HomeSearchScreen
import com.hungngo.hannomdicts.ui.settings.AttributionScreen
import com.hungngo.hannomdicts.ui.settings.SettingsScreen
import com.hungngo.hannomdicts.ui.setup.SetupScreen
import com.hungngo.hannomdicts.ui.theme.HanNomTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = hiltViewModel()
            val themeMode by appViewModel.themeMode.collectAsState(initial = "system")
            val coreDbReady by appViewModel.coreDbReady.collectAsState(initial = null)

            if (coreDbReady == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                HanNomTheme(themeMode = themeMode) {
                    val navController = rememberNavController()

                    // Recreate the graph when the import state changes so the correct
                    // start destination is applied.
                    key(coreDbReady) {
                        NavHost(
                            navController = navController,
                            startDestination = if (coreDbReady == true) "home" else "setup",
                        ) {
                            composable("setup") {
                                SetupScreen(onReady = { /* coreDbReady flow flips automatically */ })
                            }
                            composable("home") {
                                HomeSearchScreen(
                                    onCharacterClick = { codepoint ->
                                        navController.navigate("character/$codepoint")
                                    },
                                    onSavedClick = { navController.navigate("saved") },
                                    onSettingsClick = { navController.navigate("settings") },
                                )
                            }
                            composable("character/{codepoint}") { backStackEntry ->
                                val codepoint = backStackEntry.arguments
                                    ?.getString("codepoint")
                                    ?.toIntOrNull() ?: return@composable
                                CharacterDetailScreen(
                                    codepoint = codepoint,
                                    onNavigateToCharacter = { cp ->
                                        navController.navigate("character/$cp")
                                    },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable("saved") {
                                SavedScreen(
                                    onCharacterClick = { codepoint ->
                                        navController.navigate("character/$codepoint")
                                    },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    onAttributionClick = { navController.navigate("attribution") },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable("attribution") {
                                AttributionScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}
