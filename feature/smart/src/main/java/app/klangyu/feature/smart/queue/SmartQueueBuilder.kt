package app.klangyu.feature.smart.queue

import app.klangyu.core.database.entity.AnalysisResultEntity
import app.klangyu.core.model.Track
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.min
import kotlin.random.Random

/** SM-02 Smart Queue (SPEC 7.3). */
class SmartQueueBuilder {
    enum class Mode { SIMILAR, ENERGY_UP, ENERGY_DOWN, DISCOVER }

    fun build(
        seed: Track,
        seedAnalysis: AnalysisResultEntity?,
        candidates: List<Pair<Track, AnalysisResultEntity?>>,
        mode: Mode = Mode.SIMILAR,
        length: Int = 30,
        recentTrackIds: Set<Long> = emptySet(),
    ): List<Track> {
        val pool = candidates.filter { it.first.id != seed.id && it.first.id !in recentTrackIds && it.second != null }
        if (pool.isEmpty()) return listOf(seed) + candidates.map { it.first }.filter { it.id != seed.id }.take(length - 1)

        val selected = mutableListOf(seed)
        val usedIds = mutableSetOf(seed.id)
        var currentEnergy = seedAnalysis?.energy ?: 0.5f
        val energyStep = when (mode) {
            Mode.ENERGY_UP -> 0.3f / length
            Mode.ENERGY_DOWN -> -0.3f / length
            else -> 0f
        }
        var current = seed to seedAnalysis
        var targetEnergy = currentEnergy

        repeat(length - 1) {
            targetEnergy = (currentEnergy + energyStep).coerceIn(0f, 1f)
            val scored = pool.filter { it.first.id !in usedIds }
                .map { (t, a) -> t to distance(current.second, a!!, mode, t.playCount, targetEnergy) }
                .sortedBy { it.second }
            if (scored.isEmpty()) return@repeat
            val top = scored.take(10)
            var pick = sampleSoftmax(top, 0.3f)
            if (pick.artist == selected.last().artist) {
                pick = top.map { it.first }.firstOrNull { it.artist != selected.last().artist } ?: pick
            }
            selected += pick
            usedIds += pick.id
            current = pick to pool.first { it.first.id == pick.id }.second
            currentEnergy = current.second?.energy ?: currentEnergy
        }
        return selected
    }

    private fun distance(a: AnalysisResultEntity?, b: AnalysisResultEntity, mode: Mode, playCount: Int, targetEnergy: Float): Double {
        if (a == null) return 1.0
        val dEnergy = abs(a.energy - b.energy)
        val dBright = abs(a.brightness - b.brightness)
        val tempoDist = tempoDistance(a.bpm, b.bpm)
        val keyDist = camelotDistance(a.camelot, b.camelot) / 6.0
        var d = 0.25 * dEnergy + 0.10 * dBright + 0.25 * tempoDist + 0.20 * keyDist
        when (mode) {
            Mode.ENERGY_UP, Mode.ENERGY_DOWN -> d += 0.3 * abs(b.energy - targetEnergy)
            Mode.DISCOVER -> d *= (1.0 + min(playCount, 20) * 0.05)
            Mode.SIMILAR -> {}
        }
        return d
    }

    private fun tempoDistance(bpmA: Float, bpmB: Float): Double {
        fun r(x: Float) = abs(ln((x / bpmA).toDouble()) / ln(2.0))
        return min(min(r(bpmB), r(bpmB * 2)), r(bpmB * 0.5f)).coerceIn(0.0, 1.0)
    }

    private fun camelotDistance(a: String, b: String): Int {
        if (a == b) return 0
        val numA = a.dropLast(1).toIntOrNull() ?: return 6
        val numB = b.dropLast(1).toIntOrNull() ?: return 6
        val ring = min(abs(numA - numB), 12 - abs(numA - numB))
        return if (a.last() == b.last()) ring else ring + 1
    }

    private fun sampleSoftmax(scored: List<Pair<Track, Double>>, temperature: Float): Track {
        if (scored.size == 1) return scored[0].first
        val inv = scored.map { Math.exp(-it.second / temperature) }
        var r = Random.nextDouble() * inv.sum()
        for (i in inv.indices) { r -= inv[i]; if (r <= 0) return scored[i].first }
        return scored.last().first
    }
}
