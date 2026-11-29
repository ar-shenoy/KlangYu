package app.klangyu.audio.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * PB-09: Sleep timer 5–120 min, end of track, end of album; 10 s fade-out.
 */
class SleepTimer(
    private val scope: CoroutineScope,
    private val onFadeAndStop: () -> Unit,
) {
    private val _remainingMs = MutableStateFlow(0L)
    val remainingMs: StateFlow<Long> = _remainingMs.asStateFlow()

    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()

    private var job: Job? = null

    fun start(durationMinutes: Int) {
        cancel()
        val totalMs = durationMinutes.coerceIn(5, 120) * 60_000L
        _remainingMs.value = totalMs
        _isActive.value = true

        job = scope.launch {
            var left = totalMs
            while (left > 0 && isActive) {
                val step = minOf(1000L, left)
                delay(step)
                left -= step
                _remainingMs.value = left
            }
            if (isActive) {
                onFadeAndStop()
                _isActive.value = false
                _remainingMs.value = 0
            }
        }
    }

    fun startEndOfTrack() {
        cancel()
        _isActive.value = true
        _remainingMs.value = -1L
    }

    fun extend(extraMinutes: Int) {
        if (!_isActive.value) return
        val current = _remainingMs.value
        if (current < 0) return
        _remainingMs.value = current + extraMinutes.coerceIn(1, 60) * 60_000L
    }

    fun cancel() {
        job?.cancel()
        job = null
        _isActive.value = false
        _remainingMs.value = 0
    }
}
