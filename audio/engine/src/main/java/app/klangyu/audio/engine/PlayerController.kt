package app.klangyu.audio.engine

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import app.klangyu.audio.engine.automix.AutomixController
import app.klangyu.audio.engine.crossfade.CrossfadeController
import app.klangyu.audio.engine.dsp.Equaliser
import app.klangyu.audio.engine.dsp.VocalReducer
import app.klangyu.audio.engine.processor.LoudnessProcessor
import app.klangyu.audio.engine.queue.ShuffleBag
import app.klangyu.core.database.entity.AnalysisResultEntity
import app.klangyu.core.model.QueueState
import app.klangyu.core.model.RepeatMode
import app.klangyu.core.model.Track
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PlayerController(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build()
    private val deckA = createDeck()
    private val deckB = createDeck()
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
    private val _lastTransition = MutableStateFlow("")
    val lastTransition: StateFlow<String> = _lastTransition.asStateFlow()

    private var tracksById: Map<Long, Track> = emptyMap()
    private var analysisById: Map<Long, AnalysisResultEntity> = emptyMap()
    private val shuffleBag = ShuffleBag()
    private var positionJob: Job? = null
    private var persistJob: Job? = null

    val equaliser = Equaliser()
    val vocalReducer = VocalReducer()
    val loudnessProcessor = LoudnessProcessor()
    val crossfadeController = CrossfadeController(scope)
    val automixController = AutomixController(scope, crossfadeController)
    var onQueuePersist: (suspend (QueueState) -> Unit)? = null

    var automixStyle: AutomixStyle = AutomixStyle.SUBTLE
        set(value) {
            field = value
            automixController.style = value
            crossfadeController.durationSeconds = value.crossfadeSeconds()
        }
    var gaplessAlbums: Boolean = true
    var automixEnabled: Boolean = true

    private fun createDeck() = ExoPlayer.Builder(context)
        .setAudioAttributes(audioAttributes, true)
        .setHandleAudioBecomingNoisy(true)
        .setWakeMode(C.WAKE_MODE_LOCAL).build()

    fun setLibrary(tracks: List<Track>) { tracksById = tracks.associateBy { it.id } }
    fun setAnalysis(results: List<AnalysisResultEntity>) { analysisById = results.associateBy { it.trackId } }
    fun resolveQueueTracks(): List<Track> = _queue.value.trackIds.mapNotNull { tracksById[it] }

    fun setQueue(trackIds: List<Long>, startIndex: Int = 0, startPositionMs: Long = 0L) {
        val safeIndex = startIndex.coerceIn(0, (trackIds.size - 1).coerceAtLeast(0))
        _queue.value = QueueState(trackIds, safeIndex, startPositionMs, _queue.value.shuffle, _queue.value.repeatMode, System.currentTimeMillis())
        if (_queue.value.shuffle) shuffleBag.setSource(trackIds)
        loadCurrentIntoActiveDeck(startPositionMs)
    }

    fun restoreQueue(state: QueueState) {
        if (state.trackIds.isEmpty()) return
        _queue.value = state
        if (state.shuffle) shuffleBag.setSource(state.trackIds)
        loadCurrentIntoActiveDeck(state.positionMs)
    }

    fun play() { activeDeck.play(); _isPlaying.value = true; startPositionTicker(); startPersistTicker() }
    fun pause() { activeDeck.pause(); _isPlaying.value = false; stopPositionTicker(); stopPersistTicker(); persistQueue(); flushPersist() }
    fun togglePlayPause() = if (activeDeck.isPlaying) pause() else play()
    fun seekTo(positionMs: Long) { activeDeck.seekTo(positionMs.coerceAtLeast(0L)); _positionMs.value = positionMs; persistQueue() }

    fun skipToNext() {
        val q = _queue.value
        if (q.trackIds.isEmpty()) return
        val nextIndex = when {
            q.repeatMode == RepeatMode.ONE -> q.currentIndex
            q.shuffle -> { val id = shuffleBag.next() ?: return; q.trackIds.indexOf(id).takeIf { it >= 0 } ?: return }
            q.currentIndex + 1 < q.trackIds.size -> q.currentIndex + 1
            q.repeatMode == RepeatMode.ALL -> 0
            else -> return
        }
        val fromTrack = _currentTrack.value
        val toId = q.trackIds.getOrNull(nextIndex) ?: return
        val toTrack = tracksById[toId] ?: return
        val fromAnalysis = fromTrack?.let { analysisById[it.id] }
        val toAnalysis = analysisById[toId]
        _queue.value = q.copy(currentIndex = nextIndex, positionMs = 0L)

        val sameAlbum = gaplessAlbums && fromTrack != null && fromTrack.album.isNotBlank() && fromTrack.album == toTrack.album
        if (!automixEnabled || sameAlbum || fromTrack == null) {
            crossfadeController.durationSeconds = 0
            loadCurrentIntoActiveDeck(0L)
            if (_isPlaying.value) activeDeck.play()
            _lastTransition.value = if (sameAlbum) "Gapless album" else "Cut"
            return
        }

        val plan = automixController.plan(fromTrack, toTrack, fromAnalysis, toAnalysis)
        crossfadeController.durationSeconds = plan.crossfadeSeconds
        _lastTransition.value = plan.reason
        inactiveDeck.volume = 0f
        inactiveDeck.setMediaItem(mediaItemFor(toTrack), plan.startIncomingAtMs)
        inactiveDeck.prepare()
        crossfadeController.crossfade(activeDeck, inactiveDeck) {
            val tmp = activeDeck; activeDeck = inactiveDeck; inactiveDeck = tmp
            activeDeck.volume = 1f
            _currentTrack.value = toTrack
            _positionMs.value = plan.startIncomingAtMs
            persistQueue()
        }
    }

    fun skipToPrevious() {
        val q = _queue.value
        if (q.trackIds.isEmpty()) return
        if (activeDeck.currentPosition > 3_000L) { seekTo(0L); return }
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
        _queue.value = _queue.value.copy(shuffle = enabled)
        if (enabled) shuffleBag.setSource(_queue.value.trackIds) else shuffleBag.clear()
        persistQueue()
    }

    fun removeFromQueue(index: Int) {
        val q = _queue.value
        if (index !in q.trackIds.indices) return
        val newIds = q.trackIds.toMutableList().also { it.removeAt(index) }
        val newIndex = when {
            newIds.isEmpty() -> 0
            index < q.currentIndex -> q.currentIndex - 1
            index == q.currentIndex -> index.coerceAtMost(newIds.lastIndex.coerceAtLeast(0))
            else -> q.currentIndex
        }
        val wasCurrent = index == q.currentIndex
        _queue.value = q.copy(trackIds = newIds, currentIndex = newIndex)
        if (wasCurrent && newIds.isNotEmpty()) loadCurrentIntoActiveDeck(0L)
        if (newIds.isEmpty()) { pause(); _currentTrack.value = null }
        persistQueue(); flushPersist()
    }

    fun clearQueue() { pause(); _queue.value = QueueState(); _currentTrack.value = null; shuffleBag.clear(); flushPersist() }
    fun getActivePlayer(): ExoPlayer = activeDeck
    fun release() { stopPositionTicker(); stopPersistTicker(); crossfadeController.cancel(); deckA.release(); deckB.release() }
    fun attachListener(l: Player.Listener) { deckA.addListener(l); deckB.addListener(l) }
    fun detachListener(l: Player.Listener) { deckA.removeListener(l); deckB.removeListener(l) }

    private fun loadCurrentIntoActiveDeck(positionMs: Long) {
        val q = _queue.value
        if (q.trackIds.isEmpty()) { _currentTrack.value = null; return }
        val track = tracksById[q.trackIds[q.currentIndex]] ?: return
        _currentTrack.value = track
        activeDeck.volume = 1f
        activeDeck.setMediaItem(mediaItemFor(track), positionMs)
        activeDeck.prepare()
        _positionMs.value = positionMs
        persistQueue()
    }

    private fun mediaItemFor(track: Track) = MediaItem.Builder()
        .setUri(track.uri).setMediaId(track.id.toString())
        .setMediaMetadata(androidx.media3.common.MediaMetadata.Builder()
            .setTitle(track.title).setArtist(track.artist).setAlbumTitle(track.album)
            .setArtworkUri(track.albumArtUri?.let { android.net.Uri.parse(it) }).build())
        .build()

    private fun persistQueue() {
        _queue.value = _queue.value.copy(positionMs = activeDeck.currentPosition.coerceAtLeast(0L), savedAt = System.currentTimeMillis())
    }

    private fun flushPersist() {
        val state = _queue.value
        val cb = onQueuePersist ?: return
        scope.launch(Dispatchers.IO) { cb(state) }
    }

    private fun startPositionTicker() {
        positionJob?.cancel()
        positionJob = scope.launch { while (isActive) { _positionMs.value = activeDeck.currentPosition.coerceAtLeast(0L); delay(500) } }
    }
    private fun stopPositionTicker() {
        positionJob?.cancel(); positionJob = null
        _positionMs.value = activeDeck.currentPosition.coerceAtLeast(0L)
    }
    private fun startPersistTicker() {
        persistJob?.cancel()
        persistJob = scope.launch { while (isActive) { delay(5_000); persistQueue(); flushPersist() } }
    }
    private fun stopPersistTicker() { persistJob?.cancel(); persistJob = null }
}
