package app.klangyu.audio.engine

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import app.klangyu.core.model.QueueState
import app.klangyu.core.model.RepeatMode
import app.klangyu.core.model.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Two-deck playback engine (SPEC 7.1).
 *
 * Deck A and Deck B live inside the MediaLibraryService.
 * Gapless works inside each deck; crossfade / Automix are handled by
 * volume ramps between decks (AutomixController will own that later).
 *
 * Only one MediaSession is exposed; it always reflects the current deck.
 */
class PlayerController(
    private val context: Context,
) {
    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .build()

    private val deckA: ExoPlayer = createDeck()
    private val deckB: ExoPlayer = createDeck()

    /** The deck that is currently audible / controlling the session. */
    private var activeDeck: ExoPlayer = deckA
    private var inactiveDeck: ExoPlayer = deckB

    private val _queue = MutableStateFlow(QueueState())
    val queue: StateFlow<QueueState> = _queue.asStateFlow()

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private var tracksById: Map<Long, Track> = emptyMap()

    private fun createDeck(): ExoPlayer {
        return ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build().apply {
                // Gapless is enabled by default when consecutive items share the same period.
                // We rely on encoder delay/padding metadata (PB-01).
            }
    }

    fun setLibrary(tracks: List<Track>) {
        tracksById = tracks.associateBy { it.id }
    }

    fun setQueue(trackIds: List<Long>, startIndex: Int = 0, startPositionMs: Long = 0L) {
        val safeIndex = startIndex.coerceIn(0, (trackIds.size - 1).coerceAtLeast(0))
        _queue.value = QueueState(
            trackIds = trackIds,
            currentIndex = safeIndex,
            positionMs = startPositionMs,
            shuffle = _queue.value.shuffle,
            repeatMode = _queue.value.repeatMode,
            savedAt = System.currentTimeMillis(),
        )
        loadCurrentIntoActiveDeck(startPositionMs)
    }

    fun play() {
        activeDeck.play()
        _isPlaying.value = true
    }

    fun pause() {
        activeDeck.pause()
        _isPlaying.value = false
    }

    fun togglePlayPause() {
        if (activeDeck.isPlaying) pause() else play()
    }

    fun seekTo(positionMs: Long) {
        activeDeck.seekTo(positionMs.coerceAtLeast(0L))
        _positionMs.value = positionMs
        persistQueue()
    }

    fun skipToNext() {
        val q = _queue.value
        if (q.trackIds.isEmpty()) return

        val nextIndex = when {
            q.repeatMode == RepeatMode.ONE -> q.currentIndex
            q.currentIndex + 1 < q.trackIds.size -> q.currentIndex + 1
            q.repeatMode == RepeatMode.ALL -> 0
            else -> return
        }

        _queue.value = q.copy(currentIndex = nextIndex, positionMs = 0L)
        loadCurrentIntoActiveDeck(0L)
        if (_isPlaying.value) activeDeck.play()
    }

    fun skipToPrevious() {
        val q = _queue.value
        if (q.trackIds.isEmpty()) return

        // SPEC Appendix A: if > 3 s played, restart current; else previous track.
        val currentPos = activeDeck.currentPosition
        if (currentPos > 3_000L) {
            seekTo(0L)
            return
        }

        val prevIndex = when {
            q.currentIndex - 1 >= 0 -> q.currentIndex - 1
            q.repeatMode == RepeatMode.ALL -> q.trackIds.lastIndex
            else -> return
        }

        _queue.value = q.copy(currentIndex = prevIndex, positionMs = 0L)
        loadCurrentIntoActiveDeck(0L)
        if (_isPlaying.value) activeDeck.play()
    }

    fun setRepeatMode(mode: RepeatMode) {
        _queue.value = _queue.value.copy(repeatMode = mode)
        activeDeck.repeatMode = when (mode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        }
        persistQueue()
    }

    fun setShuffle(enabled: Boolean) {
        // Full shuffle-bag implementation arrives with library; for now just flag.
        _queue.value = _queue.value.copy(shuffle = enabled)
        persistQueue()
    }

    fun getActivePlayer(): ExoPlayer = activeDeck

    fun release() {
        deckA.release()
        deckB.release()
    }

    // ── internal ──────────────────────────────────────────────────────────

    private fun loadCurrentIntoActiveDeck(positionMs: Long) {
        val q = _queue.value
        if (q.trackIds.isEmpty()) {
            _currentTrack.value = null
            return
        }
        val id = q.trackIds[q.currentIndex]
        val track = tracksById[id] ?: return
        _currentTrack.value = track

        val mediaItem = MediaItem.Builder()
            .setUri(track.uri)
            .setMediaId(track.id.toString())
            .setMediaMetadata(
                androidx.media3.common.MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .setAlbumTitle(track.album)
                    .setArtworkUri(track.albumArtUri?.let { android.net.Uri.parse(it) })
                    .build()
            )
            .build()

        activeDeck.setMediaItem(mediaItem, positionMs)
        activeDeck.prepare()
        _positionMs.value = positionMs
        persistQueue()
    }

    private fun persistQueue() {
        // Real persistence (Room / DataStore) lands with the full queue repository.
        // For now we keep the in-memory StateFlow up to date so the UI and
        // MediaSession always see the current truth.
        _queue.value = _queue.value.copy(
            positionMs = activeDeck.currentPosition,
            savedAt = System.currentTimeMillis(),
        )
    }

    // Listener attachment will be done from the Service so we can update
    // MediaSession and notification on state changes.
    fun attachListener(listener: Player.Listener) {
        deckA.addListener(listener)
        deckB.addListener(listener)
    }

    fun detachListener(listener: Player.Listener) {
        deckA.removeListener(listener)
        deckB.removeListener(listener)
    }
}
