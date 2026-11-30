package app.klangyu.player.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import app.klangyu.core.model.RepeatMode
import app.klangyu.feature.player.PlayerViewModel
import app.klangyu.feature.player.ui.MiniPlayer
import app.klangyu.feature.player.ui.NowPlayingScreen
import app.klangyu.feature.queue.ui.QueueScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerHost(content: @Composable () -> Unit, viewModel: PlayerViewModel = hiltViewModel()) {
    val track by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val queue by viewModel.queue.collectAsState()
    val transition by viewModel.lastTransition.collectAsState()
    val queueTracks by viewModel.queueTracks.collectAsState()
    var showNowPlaying by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val duration = track?.durationMs ?: 0L
    val progress = if (duration > 0) positionMs.toFloat() / duration else 0f

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { content() }
            MiniPlayer(
                title = track?.title.orEmpty(),
                artist = track?.artist.orEmpty(),
                artUri = track?.albumArtUri,
                isPlaying = isPlaying,
                progress = progress,
                onPlayPause = viewModel::playPause,
                onNext = viewModel::next,
                onExpand = { showNowPlaying = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (showNowPlaying) {
            ModalBottomSheet(onDismissRequest = { showNowPlaying = false }, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
                NowPlayingScreen(
                    title = track?.title.orEmpty(),
                    artist = track?.artist.orEmpty(),
                    album = track?.album.orEmpty(),
                    artUri = track?.albumArtUri,
                    positionMs = positionMs,
                    durationMs = duration,
                    isPlaying = isPlaying,
                    shuffle = queue?.shuffle ?: false,
                    repeatMode = queue?.repeatMode ?: RepeatMode.OFF,
                    automixLabel = transition.ifBlank { if ((queue?.trackIds?.size ?: 0) > 1) "Automix ready" else "" },
                    onPlayPause = viewModel::playPause,
                    onNext = viewModel::next,
                    onPrevious = viewModel::previous,
                    onSeek = viewModel::seek,
                    onToggleShuffle = viewModel::toggleShuffle,
                    onCycleRepeat = viewModel::cycleRepeat,
                    onOpenQueue = { showNowPlaying = false; showQueue = true },
                )
            }
        }
        if (showQueue) {
            ModalBottomSheet(onDismissRequest = { showQueue = false }) {
                QueueScreen(
                    tracks = queueTracks,
                    currentIndex = queue?.currentIndex ?: 0,
                    onPlayAt = viewModel::playQueueIndex,
                    onRemoveAt = viewModel::removeFromQueue,
                    onClear = { viewModel.clearQueue(); showQueue = false },
                    onSaveAsPlaylist = viewModel::saveQueueAsPlaylist,
                    onClose = { showQueue = false },
                )
            }
        }
    }
}
