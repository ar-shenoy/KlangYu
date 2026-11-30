package app.klangyu.feature.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.klangyu.audio.engine.AutomixStyle
import app.klangyu.audio.engine.PlayerController
import app.klangyu.core.model.RepeatMode
import app.klangyu.core.model.Track
import app.klangyu.feature.playlist.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerController: PlayerController,
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {

    val currentTrack = playerController.currentTrack.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val isPlaying = playerController.isPlaying.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    val positionMs = playerController.positionMs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)
    val queue = playerController.queue.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val lastTransition = playerController.lastTransition.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _queueTracks = MutableStateFlow<List<Track>>(emptyList())
    val queueTracks: StateFlow<List<Track>> = _queueTracks.asStateFlow()

    init {
        viewModelScope.launch {
            playerController.queue.collect { _queueTracks.value = playerController.resolveQueueTracks() }
        }
        viewModelScope.launch {
            playerController.currentTrack.collect { _queueTracks.value = playerController.resolveQueueTracks() }
        }
    }

    fun playPause() = playerController.togglePlayPause()
    fun next() = playerController.skipToNext()
    fun previous() = playerController.skipToPrevious()
    fun seek(ms: Long) = playerController.seekTo(ms)
    fun toggleShuffle() = playerController.setShuffle(!(queue.value?.shuffle ?: false))
    fun cycleRepeat() {
        val next = when (queue.value?.repeatMode ?: RepeatMode.OFF) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        playerController.setRepeatMode(next)
    }
    fun playQueueIndex(index: Int) {
        val q = queue.value ?: return
        if (index !in q.trackIds.indices) return
        playerController.setQueue(q.trackIds, startIndex = index)
        playerController.play()
    }
    fun removeFromQueue(index: Int) = playerController.removeFromQueue(index)
    fun clearQueue() = playerController.clearQueue()
    fun saveQueueAsPlaylist(name: String = "Queue ${System.currentTimeMillis() % 100000}") {
        viewModelScope.launch {
            val ids = queue.value?.trackIds ?: return@launch
            if (ids.isNotEmpty()) playlistRepository.create(name, ids)
        }
    }
    fun setAutomixStyle(style: AutomixStyle) { playerController.automixStyle = style }
    fun setGaplessAlbums(on: Boolean) { playerController.gaplessAlbums = on }
    fun setCrossfadeSeconds(sec: Int) { playerController.crossfadeController.durationSeconds = sec }
}
