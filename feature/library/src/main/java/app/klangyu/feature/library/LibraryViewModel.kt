package app.klangyu.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.klangyu.audio.analysis.AnalysisPipeline
import app.klangyu.audio.engine.PlayerController
import app.klangyu.core.database.dao.AnalysisDao
import app.klangyu.core.database.entity.AlbumEntity
import app.klangyu.core.database.entity.ArtistEntity
import app.klangyu.core.model.Track
import app.klangyu.feature.library.scan.MediaStoreScanner
import app.klangyu.feature.smart.queue.SmartQueueBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: LibraryRepository,
    private val playerController: PlayerController,
    private val analysisPipeline: AnalysisPipeline,
    private val analysisDao: AnalysisDao,
) : ViewModel() {

    private val smartBuilder = SmartQueueBuilder()
    val tracks = repository.tracks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val albums = repository.albums.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val artists = repository.artists.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()
    private val _scanResult = MutableStateFlow<MediaStoreScanner.ScanResult?>(null)
    val scanResult = _scanResult.asStateFlow()
    private val _searchResults = MutableStateFlow<List<Track>>(emptyList())
    val searchResults = _searchResults.asStateFlow()
    val analysisProgress = analysisPipeline.progress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalysisPipeline.AnalysisProgress(0, 0, false))
    val genres: StateFlow<List<String>> = tracks.map { list ->
        list.mapNotNull { it.genre?.takeIf { g -> g.isNotBlank() } }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { tracks.collect { if (it.isNotEmpty()) playerController.setLibrary(it) } }
        viewModelScope.launch { analysisDao.observeAll().collect { playerController.setAnalysis(it) } }
    }

    fun scanLibrary() {
        viewModelScope.launch {
            _isScanning.value = true
            try { _scanResult.value = repository.scan() } finally { _isScanning.value = false }
        }
    }

    fun runAnalysis() {
        viewModelScope.launch {
            analysisPipeline.analyseLibrary()
            playerController.setAnalysis(analysisDao.getAll())
        }
    }

    fun search(query: String) { viewModelScope.launch { _searchResults.value = repository.search(query) } }

    fun playTrack(track: Track, allTracks: List<Track> = tracks.value) {
        val ids = allTracks.map { it.id }
        playerController.setLibrary(allTracks)
        playerController.setQueue(ids, startIndex = ids.indexOf(track.id).coerceAtLeast(0))
        playerController.play()
        viewModelScope.launch { repository.recordPlay(track.id) }
    }

    fun startSmartQueue(seed: Track, mode: SmartQueueBuilder.Mode = SmartQueueBuilder.Mode.SIMILAR) {
        viewModelScope.launch {
            val library = tracks.value
            val results = analysisDao.getAll().associateBy { it.trackId }
            playerController.setAnalysis(results.values.toList())
            val queue = smartBuilder.build(seed, results[seed.id], library.map { it to results[it.id] }, mode, 30)
            playerController.setLibrary(queue)
            playerController.setQueue(queue.map { it.id }, 0)
            playerController.play()
        }
    }

    fun tracksForGenre(genre: String) = tracks.value.filter { it.genre.equals(genre, ignoreCase = true) }
    fun toggleFavourite(track: Track) { viewModelScope.launch { repository.setFavourite(track.id, !track.isFavourite) } }
}
