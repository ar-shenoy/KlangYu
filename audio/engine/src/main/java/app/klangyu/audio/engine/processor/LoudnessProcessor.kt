package app.klangyu.audio.engine.processor

class LoudnessProcessor {
    enum class Mode { OFF, TRACK, ALBUM }
    var mode: Mode = Mode.OFF
    private var gainLinear: Float = 1f

    fun setReplayGain(trackGainDb: Float?, albumGainDb: Float?, lufs: Float?) {
        val targetLufs = -14f
        val gainDb = when (mode) {
            Mode.OFF -> 0f
            Mode.TRACK -> trackGainDb ?: (lufs?.let { targetLufs - it } ?: 0f)
            Mode.ALBUM -> albumGainDb ?: trackGainDb ?: (lufs?.let { targetLufs - it } ?: 0f)
        }.coerceIn(-15f, 15f)
        gainLinear = Math.pow(10.0, gainDb / 20.0).toFloat()
    }

    fun process(samples: FloatArray) {
        if (mode == Mode.OFF || gainLinear == 1f) return
        for (i in samples.indices) samples[i] *= gainLinear
    }
}
