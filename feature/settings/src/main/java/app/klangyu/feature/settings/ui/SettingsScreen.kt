package app.klangyu.feature.settings.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.klangyu.audio.engine.AutomixStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    crossfadeSeconds: Int,
    onCrossfadeChange: (Int) -> Unit,
    automixStyle: AutomixStyle,
    onAutomixStyleChange: (AutomixStyle) -> Unit,
    gaplessAlbums: Boolean,
    onGaplessAlbumsChange: (Boolean) -> Unit,
    loudnessMode: String,
    onLoudnessModeChange: (String) -> Unit,
    vocalReduction: Float,
    onVocalReductionChange: (Float) -> Unit,
    isPro: Boolean,
    onOpenPro: () -> Unit,
    onRunAnalysis: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        Column(
            modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text("Playback", style = MaterialTheme.typography.titleMedium)
            Text("Crossfade: ${crossfadeSeconds}s")
            Slider(value = crossfadeSeconds.toFloat(), onValueChange = { onCrossfadeChange(it.toInt()) }, valueRange = 0f..12f, steps = 11)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AutomixStyle.entries.forEach { style ->
                    FilterChip(selected = automixStyle == style, onClick = { onAutomixStyleChange(style) }, label = { Text(style.name.lowercase().replaceFirstChar { it.uppercase() }) })
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Gapless albums")
                Switch(checked = gaplessAlbums, onCheckedChange = onGaplessAlbumsChange)
            }
            HorizontalDivider()
            Text("Loudness", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("OFF", "TRACK", "ALBUM").forEach { mode ->
                    FilterChip(selected = loudnessMode == mode, onClick = { onLoudnessModeChange(mode) }, label = { Text(mode) })
                }
            }
            HorizontalDivider()
            Text("Vocal reduction: ${(vocalReduction * 100).toInt()}%")
            Slider(value = vocalReduction, onValueChange = onVocalReductionChange, valueRange = 0f..1f)
            HorizontalDivider()
            OutlinedButton(onClick = onRunAnalysis, modifier = Modifier.fillMaxWidth()) { Text("Re-analyse library") }
            HorizontalDivider()
            if (isPro) Text("Pro unlocked — thank you", color = MaterialTheme.colorScheme.primary)
            else Button(onClick = onOpenPro, modifier = Modifier.fillMaxWidth()) { Text("Unlock Pro (one-time)") }
            HorizontalDivider()
            Text("Klangyu 0.4.0 — local-first music player\nYour realm of sound", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
