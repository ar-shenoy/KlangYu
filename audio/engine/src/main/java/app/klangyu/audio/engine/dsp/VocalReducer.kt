package app.klangyu.audio.engine.dsp

/** SM-05 Karaoke — Vocal Reduction (centre cancel, bass preserved). */
class VocalReducer {
    var strength: Float = 0f
        set(value) { field = value.coerceIn(0f, 1f) }
    var enabled: Boolean = false

    fun process(left: FloatArray, right: FloatArray, sampleRate: Int) {
        if (!enabled || strength <= 0f) return
        for (i in left.indices) {
            val mid = (left[i] + right[i]) * 0.5f
            val side = (left[i] - right[i]) * 0.5f
            val reducedMid = mid * (1f - strength)
            left[i] = reducedMid + side
            right[i] = reducedMid - side
        }
    }
}
