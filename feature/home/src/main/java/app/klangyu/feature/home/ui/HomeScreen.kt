package app.klangyu.feature.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.klangyu.core.designsystem.components.AlbumArt
import app.klangyu.core.model.Track

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    recentTracks: List<Track>,
    continueTrack: Track?,
    onPlayTrack: (Track) -> Unit,
    onOpenLibrary: () -> Unit,
    onSmartQueue: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Klangyu") }) }) { padding ->
        LazyColumn(
            modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Text("Continue", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                if (continueTrack != null) {
                    Card(Modifier.fillMaxWidth().clickable { onPlayTrack(continueTrack) }) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AlbumArt(artUri = continueTrack.albumArtUri, title = continueTrack.title, size = 56.dp, cornerRadius = 6.dp)
                            Column(Modifier.weight(1f)) {
                                Text(continueTrack.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(continueTrack.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else {
                    Text("Nothing to resume yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                Text("Recently added", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                if (recentTracks.isEmpty()) {
                    Text("Scan your library to get started", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onOpenLibrary) { Text("Open library") }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recentTracks.take(12), key = { it.id }) { track ->
                            Card(Modifier.width(140.dp).clickable { onPlayTrack(track) }) {
                                Column(Modifier.padding(8.dp)) {
                                    AlbumArt(artUri = track.albumArtUri, title = track.title, size = 124.dp, cornerRadius = 8.dp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(track.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(track.artist, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text("Made for you", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                val seed = continueTrack ?: recentTracks.firstOrNull()
                if (seed != null) {
                    OutlinedButton(onClick = { onSmartQueue(seed) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Smart Queue from current track")
                    }
                } else {
                    Text("Analyse your library to unlock Smart Queue", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
