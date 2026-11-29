package app.klangyu.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.klangyu.audio.engine.PlayerController
import app.klangyu.core.database.entity.AlbumEntity
import app.klangyu.core.database.entity.ArtistEntity
import app.klangyu.core.model.Track
import app.klangyu.feature.library.scan.MediaStoreScanner
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: LibraryRepository,
    private val playerController: PlayerController,
) : ViewModel() {

    val tracks: StateFlow<List<Track>> = repository.tracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val albums: StateFlow<List<AlbumEntity>> = repository.albums
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val artists: StateFlow<List<ArtistEntity>> = repository.artists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    private val _scanResult = MutableStateFlow<MediaStoreScanner.ScanResult?>(null)
    val scanResult: StateFlow<MediaStoreScanner.ScanResult?> = _scanResult.asStateFlow()
    private val _searchResults = MutableStateFlow<List<Track>>(emptyList())
    val searchResults: StateFlow<List<Track>> = _searchResults.asStateFlow()

    fun scanLibrary() {
        viewModelScope.launch {
            _isScanning.value = true
            try {
                _scanResult.value = repository.scan()
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun search(query: String) {
        viewModelScope.launch { _searchResults.value = repository.search(query) }
    }

    fun playTrack(track: Track, allTracks: List<Track> = tracks.value) {
        val ids = allTracks.map { it.id }
        val index = ids.indexOf(track.id).coerceAtLeast(0)
        playerController.setLibrary(allTracks)
        playerController.setQueue(ids, startIndex = index)
        playerController.play()
        viewModelScope.launch { repository.recordPlay(track.id) }
    }

    fun playAll(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        playerController.setLibrary(tracks)
        playerController.setQueue(tracks.map { it.id }, startIndex = 0)
        playerController.play()
    }

    fun toggleFavourite(track: Track) {
        viewModelScope.launch { repository.setFavourite(track.id, !track.isFavourite) }
    }
}
