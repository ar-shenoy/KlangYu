package app.klangyu.feature.library.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.klangyu.core.designsystem.components.AlbumArt
import app.klangyu.core.model.Track
import app.klangyu.feature.library.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(viewModel: LibraryViewModel = hiltViewModel()) {
    val tracks by viewModel.tracks.collectAsState()
    val albums by viewModel.albums.collectAsState()
    val artists by viewModel.artists.collectAsState()
    val genres by viewModel.genres.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val scanResult by viewModel.scanResult.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    val tabs = listOf("Songs", "Albums", "Artists", "Genres")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Library") },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) { Icon(Icons.Default.Search, "Search") }
                    IconButton(onClick = { viewModel.runAnalysis() }) { Icon(Icons.Default.AutoAwesome, "Analyse") }
                    IconButton(onClick = { viewModel.scanLibrary() }, enabled = !isScanning) {
                        if (isScanning) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Default.Refresh, "Scan")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (showSearch) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it; viewModel.search(it) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search songs, artists, albums…") },
                    singleLine = true,
                )
            }
            scanResult?.let {
                if (!isScanning) Text(
                    "Scanned ${it.trackCount} tracks in ${it.durationMs} ms",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            if (showSearch && searchQuery.isNotBlank()) {
                TrackList(searchResults, { viewModel.playTrack(it, searchResults) }, viewModel::toggleFavourite)
            } else {
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { i, title -> Tab(selected = selectedTab == i, onClick = { selectedTab = i }, text = { Text(title) }) }
                }
                when (selectedTab) {
                    0 -> if (tracks.isEmpty() && !isScanning) EmptyLibrary { viewModel.scanLibrary() }
                         else TrackList(tracks, viewModel::playTrack, viewModel::toggleFavourite)
                    1 -> AlbumList(albums)
                    2 -> ArtistList(artists)
                    3 -> GenreList(genres) { g ->
                        val list = viewModel.tracksForGenre(g)
                        if (list.isNotEmpty()) viewModel.playTrack(list.first(), list)
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackList(tracks: List<Track>, onPlay: (Track) -> Unit, onToggleFav: (Track) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.fillMaxSize()) {
        items(tracks, key = { it.id }) { track ->
            Row(
                Modifier.fillMaxWidth().clickable { onPlay(track) }.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AlbumArt(artUri = track.albumArtUri, title = track.title, size = 48.dp, cornerRadius = 4.dp)
                Column(Modifier.weight(1f)) {
                    Text(track.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onToggleFav(track) }) {
                    Icon(
                        if (track.isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        "Favourite",
                        tint = if (track.isFavourite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumList(albums: List<app.klangyu.core.database.entity.AlbumEntity>) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(albums, key = { it.id }) { album ->
            Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AlbumArt(artUri = album.artUri, title = album.title, size = 56.dp, cornerRadius = 6.dp)
                Column {
                    Text(album.title, style = MaterialTheme.typography.bodyLarge)
                    Text("${album.albumArtist ?: "Unknown"} · ${album.trackCount} tracks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ArtistList(artists: List<app.klangyu.core.database.entity.ArtistEntity>) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(artists, key = { it.id }) { artist ->
            Column(Modifier.padding(vertical = 8.dp)) {
                Text(artist.name, style = MaterialTheme.typography.bodyLarge)
                Text("${artist.trackCount} tracks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun GenreList(genres: List<String>, onGenre: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(genres, key = { it }) { genre ->
            Text(genre, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth().clickable { onGenre(genre) }.padding(vertical = 12.dp))
        }
    }
}

@Composable
private fun EmptyLibrary(onScan: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No music yet", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("Grant audio permission and scan your library", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onScan) { Text("Scan library") }
        }
    }
}
