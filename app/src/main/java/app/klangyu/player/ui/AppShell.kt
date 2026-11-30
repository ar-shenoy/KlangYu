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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.klangyu.audio.engine.AutomixStyle
import app.klangyu.audio.engine.PlayerController
import app.klangyu.core.datastore.PlaybackSettings
import app.klangyu.feature.home.ui.HomeScreen
import app.klangyu.feature.library.LibraryViewModel
import app.klangyu.feature.library.ui.LibraryScreen
import app.klangyu.feature.settings.ui.SettingsScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: PlaybackSettings,
    private val playerController: PlayerController,
) : ViewModel() {
    val state = settings.state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaybackSettings.State())

    fun setCrossfade(sec: Int) {
        viewModelScope.launch {
            settings.setCrossfade(sec)
            playerController.crossfadeController.durationSeconds = sec
        }
    }
    fun setAutomix(style: AutomixStyle) {
        viewModelScope.launch {
            settings.setAutomixStyle(style.name)
            playerController.automixStyle = style
        }
    }
    fun setGapless(on: Boolean) {
        viewModelScope.launch {
            settings.setGaplessAlbums(on)
            playerController.gaplessAlbums = on
        }
    }
    fun setLoudness(mode: String) {
        viewModelScope.launch { settings.setLoudnessMode(mode) }
    }
    fun setVocal(v: Float) {
        viewModelScope.launch {
            settings.setVocalReduction(v)
            playerController.vocalReducer.strength = v
            playerController.vocalReducer.enabled = v > 0f
        }
    }
}

@Composable
fun AppShell(
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
) {
    var tab by remember { mutableIntStateOf(0) }
    val tracks by libraryViewModel.tracks.collectAsState()
    val recent = tracks.sortedByDescending { it.id }.take(20)
    val continueTrack = tracks.firstOrNull()
    val settings by settingsViewModel.state.collectAsState()
    var isPro by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // initial apply happens as state flows in
    }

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
                crossfadeSeconds = settings.crossfadeSeconds,
                onCrossfadeChange = settingsViewModel::setCrossfade,
                automixStyle = runCatching { AutomixStyle.valueOf(settings.automixStyle) }.getOrDefault(AutomixStyle.SUBTLE),
                onAutomixStyleChange = settingsViewModel::setAutomix,
                gaplessAlbums = settings.gaplessAlbums,
                onGaplessAlbumsChange = settingsViewModel::setGapless,
                loudnessMode = settings.loudnessMode,
                onLoudnessModeChange = settingsViewModel::setLoudness,
                vocalReduction = settings.vocalReduction,
                onVocalReductionChange = settingsViewModel::setVocal,
                isPro = isPro,
                onOpenPro = { isPro = true },
                onRunAnalysis = { libraryViewModel.runAnalysis() },
                modifier = Modifier.padding(padding),
            )
        }
    }
}
