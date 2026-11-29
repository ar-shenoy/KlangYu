package app.klangyu.feature.lyrics

import javax.inject.Inject
import javax.inject.Singleton

data class LyricsLine(val timeMs: Long, val text: String)
data class Lyrics(val trackId: Long, val plain: String?, val synced: List<LyricsLine>)

@Singleton
class LyricsRepository @Inject constructor() {
    private val cache = mutableMapOf<Long, Lyrics>()
    fun get(trackId: Long): Lyrics? = cache[trackId]
    fun put(lyrics: Lyrics) { cache[lyrics.trackId] = lyrics }

    fun parseLrc(trackId: Long, lrc: String): Lyrics {
        val lines = mutableListOf<LyricsLine>()
        val plain = StringBuilder()
        val regex = Regex("""\[(\d{2}):(\d{2})\.(\d{2,3})](.*)""")
        lrc.lineSequence().forEach { line ->
            val m = regex.find(line)
            if (m != null) {
                val min = m.groupValues[1].toLong()
                val sec = m.groupValues[2].toLong()
                val ms = m.groupValues[3].padEnd(3, '0').take(3).toLong()
                val text = m.groupValues[4].trim()
                lines += LyricsLine(min * 60_000 + sec * 1000 + ms, text)
                plain.appendLine(text)
            } else if (line.isNotBlank() && !line.startsWith("[")) {
                plain.appendLine(line)
            }
        }
        return Lyrics(trackId, plain.toString().ifBlank { null }, lines).also { put(it) }
    }
}
