package app.klangyu.core.designsystem.palette

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ArtPalette(
    val dominant: Color,
    val vibrant: Color,
    val darkVibrant: Color,
    val muted: Color,
    val darkMuted: Color,
    val lightVibrant: Color,
) {
    val backdrop: Color get() = darkVibrant.takeIf { it != Color.Unspecified }
        ?: darkMuted.takeIf { it != Color.Unspecified }
        ?: dominant

    val accent: Color get() = vibrant.takeIf { it != Color.Unspecified }
        ?: lightVibrant.takeIf { it != Color.Unspecified }
        ?: dominant

    companion object {
        val Empty = ArtPalette(
            dominant = Color.Unspecified,
            vibrant = Color.Unspecified,
            darkVibrant = Color.Unspecified,
            muted = Color.Unspecified,
            darkMuted = Color.Unspecified,
            lightVibrant = Color.Unspecified,
        )
    }
}

@Composable
fun rememberArtPalette(artUri: String?): ArtPalette {
    val context = LocalContext.current
    var palette by remember(artUri) { mutableStateOf(ArtPalette.Empty) }

    LaunchedEffect(artUri) {
        if (artUri.isNullOrBlank()) {
            palette = ArtPalette.Empty
            return@LaunchedEffect
        }
        palette = withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(artUri)
                    .allowHardware(false)
                    .build()
                val result = context.imageLoader.execute(request)
                if (result !is SuccessResult) return@runCatching ArtPalette.Empty
                val drawable = result.drawable
                val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: return@runCatching ArtPalette.Empty
                val safe = if (bitmap.config == Bitmap.Config.HARDWARE) {
                    bitmap.copy(Bitmap.Config.ARGB_8888, false)
                } else bitmap
                val p = Palette.from(safe).maximumColorCount(16).generate()
                ArtPalette(
                    dominant = p.dominantSwatch?.rgb?.let { Color(it) } ?: Color.Unspecified,
                    vibrant = p.vibrantSwatch?.rgb?.let { Color(it) } ?: Color.Unspecified,
                    darkVibrant = p.darkVibrantSwatch?.rgb?.let { Color(it) } ?: Color.Unspecified,
                    muted = p.mutedSwatch?.rgb?.let { Color(it) } ?: Color.Unspecified,
                    darkMuted = p.darkMutedSwatch?.rgb?.let { Color(it) } ?: Color.Unspecified,
                    lightVibrant = p.lightVibrantSwatch?.rgb?.let { Color(it) } ?: Color.Unspecified,
                )
            }.getOrDefault(ArtPalette.Empty)
        }
    }
    return palette
}
