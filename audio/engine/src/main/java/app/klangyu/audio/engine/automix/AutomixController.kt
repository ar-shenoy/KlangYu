package app.klangyu.audio.engine.automix

import app.klangyu.audio.engine.AutomixStyle
import app.klangyu.audio.engine.crossfade.CrossfadeController
import app.klangyu.core.database.entity.AnalysisResultEntity
import app.klangyu.core.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs
import kotlin.math.min

/**
 * Automix planner oriented at Spotify Automix / Apple Music crossfade behaviour.
 * Uses outro→intro alignment, BPM ratio, Camelot, energy continuity.
 */
class AutomixController(
    private val scope: CoroutineScope,
    private val crossfade: CrossfadeController,
) {
    var style: AutomixStyle = AutomixStyle.SUBTLE
        set(value) {
            field = value
            crossfade.durationSeconds = plannedCrossfadeSeconds(null, null)
        }

    data class TransitionPlan(
        val crossfadeSeconds: Int,
        val startOutgoingAtMs: Long,
        val startIncomingAtMs: Long,
        val score: Double,
        val reason: String,
    )

    fun plan(
        from: Track,
        to: Track,
        fromAnalysis: AnalysisResultEntity?,
        toAnalysis: AnalysisResultEntity?,
    ): TransitionPlan {
        val baseCf = plannedCrossfadeSeconds(fromAnalysis, toAnalysis)
        val bpmScore = tempoCompatibility(fromAnalysis?.bpm, toAnalysis?.bpm)
        val keyScore = keyCompatibility(fromAnalysis?.camelot, toAnalysis?.camelot)
        val energyScore = energyCompatibility(fromAnalysis?.energy, toAnalysis?.energy)

        val outgoingStart = when {
            fromAnalysis != null && fromAnalysis.outroStartMs > 0 ->
                (fromAnalysis.outroStartMs - baseCf * 500L).coerceAtLeast(0L)
            else -> (from.durationMs - baseCf * 1000L).coerceAtLeast(0L)
        }
        val incomingStart = when {
            toAnalysis != null && toAnalysis.introEndMs > 0 && style != AutomixStyle.PARTY ->
                (toAnalysis.introEndMs * 0.3f).toLong().coerceAtMost(8_000L)
            else -> 0L
        }

        val score = 0.35 * bpmScore + 0.30 * keyScore + 0.20 * energyScore + 0.15
        val reason = buildString {
            append(style.name.lowercase())
            fromAnalysis?.bpm?.let { append(" · ${it.toInt()}→") }
            toAnalysis?.bpm?.let { append("${it.toInt()}bpm") }
            toAnalysis?.camelot?.let { append(" · $it") }
        }

        return TransitionPlan(baseCf, outgoingStart, incomingStart, score, reason)
    }

    private fun plannedCrossfadeSeconds(from: AnalysisResultEntity?, to: AnalysisResultEntity?): Int {
        val base = when (style) {
            AutomixStyle.SUBTLE -> 4
            AutomixStyle.SMOOTH -> 10
            AutomixStyle.PARTY -> 2
        }
        if (style == AutomixStyle.SMOOTH && from != null && to != null) {
            val ratio = maxOf(from.bpm, to.bpm) / minOf(from.bpm, to.bpm).coerceAtLeast(1f)
            if (ratio < 1.08f) return 12
        }
        return base
    }

    private fun tempoCompatibility(a: Float?, b: Float?): Double {
        if (a == null || b == null) return 0.5
        fun ratio(x: Float, y: Float) = maxOf(x, y) / minOf(x, y).coerceAtLeast(1f)
        val r = min(ratio(a, b), min(ratio(a, b * 2), ratio(a * 2, b)))
        return when {
            r < 1.03f -> 1.0
            r < 1.08f -> 0.85
            r < 1.15f -> 0.6
            else -> 0.3
        }
    }

    private fun keyCompatibility(a: String?, b: String?): Double {
        if (a == null || b == null) return 0.5
        if (a == b) return 1.0
        val numA = a.dropLast(1).toIntOrNull() ?: return 0.4
        val numB = b.dropLast(1).toIntOrNull() ?: return 0.4
        val ring = min(abs(numA - numB), 12 - abs(numA - numB))
        val sameMode = a.last() == b.last()
        return when {
            ring == 1 && sameMode -> 0.9
            ring == 0 && !sameMode -> 0.85
            ring <= 2 -> 0.65
            else -> 0.35
        }
    }

    private fun energyCompatibility(a: Float?, b: Float?): Double {
        if (a == null || b == null) return 0.5
        val delta = abs(a - b)
        return when (style) {
            AutomixStyle.PARTY -> if (delta < 0.35f) 0.9 else 0.5
            AutomixStyle.SMOOTH -> if (delta < 0.15f) 1.0 else (1.0 - delta).coerceAtLeast(0.2)
            AutomixStyle.SUBTLE -> if (delta < 0.2f) 0.95 else (0.9 - delta).coerceAtLeast(0.3)
        }
    }
}
