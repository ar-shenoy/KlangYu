package app.klangyu.core.model

/**
 * Persisted queue (SPEC section 6 + PB-06).
 * Written every 5 s while playing and on pause/seek/track change.
 */
data class QueueState(
    val trackIds: List<Long> = emptyList(),
    val currentIndex: Int = 0,
    val positionMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val savedAt: Long = 0L,
)

enum class RepeatMode {
    OFF,
    ALL,
    ONE,
}
