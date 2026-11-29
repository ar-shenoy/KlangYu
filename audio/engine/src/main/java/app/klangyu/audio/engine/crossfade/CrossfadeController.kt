package app.klangyu.audio.engine.crossfade

import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * PB-03: Crossfade 0–12 s, default off, equal-power curve.
 *
 * Never crossfades consecutive tracks of the same album when Gapless albums is on
 * (handled by the caller before requesting a crossfade).
 *
 * Automix (SM-03) will later extend this controller; for M1 we only do plain
 * equal-power volume ramps between the two decks.
 */
class CrossfadeController(
    private val scope: CoroutineScope,
) {
    /** Seconds. 0 = off (hard cut). */
    var durationSeconds: Int = 0
        set(value) {
            field = value.coerceIn(0, 12)
        }

    private var job: Job? = null

    /**
     * Start equal-power crossfade from [outgoing] to [incoming].
     * Caller must have already prepared [incoming] at the correct position.
     */
    fun crossfade(
        outgoing: ExoPlayer,
        incoming: ExoPlayer,
        onComplete: () -> Unit,
    ) {
        job?.cancel()
        if (durationSeconds <= 0) {
            outgoing.pause()
            outgoing.volume = 1f
            incoming.volume = 1f
            incoming.play()
            onComplete()
            return
        }

        val durationMs = durationSeconds * 1000L
        val steps = (durationMs / 16).toInt().coerceAtLeast(1)
        val stepMs = durationMs / steps

        incoming.volume = 0f
        incoming.play()

        job = scope.launch {
            for (i in 0..steps) {
                if (!isActive) break
                val t = i.toFloat() / steps
                val outGain = cos(t * PI / 2).toFloat()
                val inGain = sin(t * PI / 2).toFloat()
                outgoing.volume = outGain
                incoming.volume = inGain
                delay(stepMs)
            }
            outgoing.pause()
            outgoing.volume = 1f
            incoming.volume = 1f
            onComplete()
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}
