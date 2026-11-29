package app.klangyu.player.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import app.klangyu.core.model.RepeatMode
import app.klangyu.feature.player.PlayerViewModel
import app.klangyu.feature.player.ui.MiniPlayer
import app.klangyu.feature.player.ui.NowPlayingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerHost(
    content: @Composable () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val track by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val queue by viewModel.queue.collectAsState()

    var showNowPlaying by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
            MiniPlayer(
                title = track?.title.orEmpty(),
                artist = track?.artist.orEmpty(),
                isPlaying = isPlaying,
                onPlayPause = viewModel::playPause,
                onNext = viewModel::next,
                onExpand = { showNowPlaying = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (showNowPlaying) {
            ModalBottomSheet(
                onDismissRequest = { showNowPlaying = false },
                sheetState = sheetState,
            ) {
                NowPlayingScreen(
                    title = track?.title.orEmpty(),
                    artist = track?.artist.orEmpty(),
                    positionMs = positionMs,
                    durationMs = track?.durationMs ?: 0L,
                    isPlaying = isPlaying,
                    shuffle = queue?.shuffle ?: false,
                    repeatMode = queue?.repeatMode ?: RepeatMode.OFF,
                    onPlayPause = viewModel::playPause,
                    onNext = viewModel::next,
                    onPrevious = viewModel::previous,
                    onSeek = viewModel::seek,
                    onToggleShuffle = viewModel::toggleShuffle,
                    onCycleRepeat = viewModel::cycleRepeat,
                )
            }
        }
    }
}
