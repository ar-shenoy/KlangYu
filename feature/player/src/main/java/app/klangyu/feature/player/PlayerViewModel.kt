package app.klangyu.feature.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.klangyu.audio.engine.PlayerController
import app.klangyu.core.model.RepeatMode
import app.klangyu.core.model.Track
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerController: PlayerController,
) : ViewModel() {

    val currentTrack: StateFlow<Track?> = playerController.currentTrack
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val isPlaying: StateFlow<Boolean> = playerController.isPlaying
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val positionMs: StateFlow<Long> = playerController.positionMs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val queue = playerController.queue
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun playPause() = playerController.togglePlayPause()
    fun next() = playerController.skipToNext()
    fun previous() = playerController.skipToPrevious()
    fun seek(ms: Long) = playerController.seekTo(ms)
    fun toggleShuffle() {
        val current = queue.value?.shuffle ?: false
        playerController.setShuffle(!current)
    }
    fun cycleRepeat() {
        val next = when (queue.value?.repeatMode ?: RepeatMode.OFF) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        playerController.setRepeatMode(next)
    }
}
