package app.klangyu.feature.player.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.klangyu.core.designsystem.components.AlbumArt
import app.klangyu.core.designsystem.palette.rememberArtPalette

@Composable
fun MiniPlayer(
    title: String,
    artist: String,
    artUri: String? = null,
    isPlaying: Boolean,
    progress: Float = 0f,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (title.isEmpty()) return

    val palette = rememberArtPalette(artUri)
    val fallback = MaterialTheme.colorScheme.primary
    val target = if (palette.accent != Color.Unspecified) palette.accent else fallback
    val accent by animateColorAsState(target, tween(400), label = "miniAccent")

    Column(modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(2.dp),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Row(
            Modifier.fillMaxWidth().height(64.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onExpand).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedContent(
                targetState = artUri to title,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "miniArt",
            ) { (uri, t) ->
                AlbumArt(artUri = uri, title = t, size = 48.dp, cornerRadius = 4.dp)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onPlayPause) {
                Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, null)
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Filled.SkipNext, null)
            }
        }
    }
}
