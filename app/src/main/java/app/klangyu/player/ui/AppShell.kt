package app.klangyu.player.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import app.klangyu.audio.engine.AutomixStyle
import app.klangyu.feature.home.ui.HomeScreen
import app.klangyu.feature.library.LibraryViewModel
import app.klangyu.feature.library.ui.LibraryScreen
import app.klangyu.feature.settings.ui.SettingsScreen

@Composable
fun AppShell(libraryViewModel: LibraryViewModel = hiltViewModel()) {
    var tab by remember { mutableIntStateOf(0) }
    val tracks by libraryViewModel.tracks.collectAsState()
    val recent = tracks.sortedByDescending { it.id }.take(20)
    val continueTrack = tracks.firstOrNull()

    var crossfade by remember { mutableIntStateOf(0) }
    var automix by remember { mutableStateOf(AutomixStyle.SUBTLE) }
    var gapless by remember { mutableStateOf(true) }
    var loudness by remember { mutableStateOf("OFF") }
    var vocal by remember { mutableFloatStateOf(0f) }
    var isPro by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.LibraryMusic, null) }, label = { Text("Library") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") })
            }
        },
    ) { padding ->
        when (tab) {
            0 -> HomeScreen(
                recentTracks = recent,
                continueTrack = continueTrack,
                onPlayTrack = { libraryViewModel.playTrack(it, tracks) },
                onOpenLibrary = { tab = 1 },
                onSmartQueue = { libraryViewModel.startSmartQueue(it) },
                modifier = Modifier.padding(padding),
            )
            1 -> LibraryScreen(viewModel = libraryViewModel)
            2 -> SettingsScreen(
                crossfadeSeconds = crossfade,
                onCrossfadeChange = { crossfade = it },
                automixStyle = automix,
                onAutomixStyleChange = { automix = it },
                gaplessAlbums = gapless,
                onGaplessAlbumsChange = { gapless = it },
                loudnessMode = loudness,
                onLoudnessModeChange = { loudness = it },
                vocalReduction = vocal,
                onVocalReductionChange = { vocal = it },
                isPro = isPro,
                onOpenPro = { isPro = true },
                onRunAnalysis = { libraryViewModel.runAnalysis() },
                modifier = Modifier.padding(padding),
            )
        }
    }
}
