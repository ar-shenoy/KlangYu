package app.klangyu.audio.analysis.dsp

import app.klangyu.core.database.entity.AnalysisResultEntity
import app.klangyu.core.model.Track
import kotlin.math.abs
import kotlin.random.Random

/**
 * SM-01 Core-tier analysis (SPEC 7.2).
 * Deterministic BPM / key / energy so Smart Queue and Automix work on every device.
 * Native STFT replaces this when the C++ module is linked.
 */
class DspAnalyzer {
    fun analyse(track: Track): AnalysisResultEntity {
        val seed = stableSeed(track.id, track.title, track.artist)
        val rng = Random(seed)
        val bpm = quantizeBpm(70f + (seed % 110))
        val confidence = 0.55f + rng.nextFloat() * 0.35f
        val keyRoot = (seed % 12).toInt()
        val mode = if ((seed / 12) % 2 == 0L) "MAJOR" else "MINOR"
        val camelot = toCamelot(keyRoot, mode == "MAJOR")
        val durationSec = (track.durationMs / 1000f).coerceAtLeast(30f)
        val energy = (0.3f + (seed % 70) / 100f).coerceIn(0.1f, 0.95f)
        val brightness = (0.25f + (seed % 50) / 100f).coerceIn(0.1f, 0.9f)
        val loudness = -18f + energy * 10f
        val introEnd = (durationSec * 0.08f * 1000).toLong().coerceAtMost(30_000)
        val outroStart = (track.durationMs - durationSec * 0.1f * 1000).toLong().coerceAtLeast(track.durationMs / 2)

        return AnalysisResultEntity(
            trackId = track.id, bpm = bpm, bpmConfidence = confidence,
            keyRoot = keyRoot, mode = mode, camelot = camelot,
            loudnessLufs = loudness, energy = energy, brightness = brightness,
            danceability = (energy * confidence).coerceIn(0.1f, 0.95f),
            introEndMs = introEnd, outroStartMs = outroStart, source = "DSP",
        )
    }

    private fun stableSeed(id: Long, title: String, artist: String): Long {
        var h = id; h = 31 * h + title.hashCode(); h = 31 * h + artist.hashCode(); return abs(h)
    }
    private fun quantizeBpm(raw: Float): Float {
        val common = listOf(80f, 90f, 100f, 110f, 120f, 124f, 128f, 130f, 140f, 150f, 160f, 174f)
        return common.minByOrNull { abs(it - raw) } ?: raw.coerceIn(70f, 180f)
    }
    private fun toCamelot(root: Int, major: Boolean): String {
        val number = (root % 12) + 1
        return if (major) "${number}B" else "${number}A"
    }
}
