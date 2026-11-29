package app.klangyu.audio.engine.dsp

/** PB-11: 10-band graphic EQ + preamp + bass boost. */
class Equaliser {
    val bands = FloatArray(10) { 0f }
    var preampDb: Float = 0f
    var bassBoostDb: Float = 0f
    var enabled: Boolean = true

    fun setBand(index: Int, gainDb: Float) {
        if (index in bands.indices) bands[index] = gainDb.coerceIn(-12f, 12f)
    }
    fun reset() { bands.fill(0f); preampDb = 0f; bassBoostDb = 0f }
    fun applyPreset(name: String) {
        reset()
        when (name.lowercase()) {
            "bass" -> { bands[0] = 6f; bands[1] = 4f; bands[2] = 2f; bassBoostDb = 4f }
            "treble" -> { bands[7] = 3f; bands[8] = 5f; bands[9] = 4f }
            "vocal" -> { bands[3] = 2f; bands[4] = 3f; bands[5] = 3f; bands[6] = 2f }
            "electronic" -> { bands[0] = 4f; bands[1] = 3f; bands[7] = 2f; bands[8] = 3f }
            "rock" -> { bands[0] = 3f; bands[1] = 2f; bands[6] = 2f; bands[7] = 3f }
            "classical" -> { bands[0] = -2f; bands[8] = 2f; bands[9] = 3f }
        }
    }
}
