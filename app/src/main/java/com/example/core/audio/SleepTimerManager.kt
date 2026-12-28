package com.example.core.audio

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SleepTimerManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var timerJob: Job? = null

    private val _remainingMs = MutableStateFlow<Long?>(null)
    val remainingMs: StateFlow<Long?> = _remainingMs.asStateFlow()

    private val _endOfTrackMode = MutableStateFlow(false)
    val endOfTrackMode: StateFlow<Boolean> = _endOfTrackMode.asStateFlow()

    fun start(
        durationMinutes: Int,
        onVolumeChange: (Float) -> Unit,
        onFinishPause: () -> Unit
    ) {
        cancel(onVolumeChange)
        val totalMs = durationMinutes * 60_000L
        timerJob = scope.launch {
            var left = totalMs
            while (left > 0L) {
                _remainingMs.value = left
                if (left <= 10_000L) {
                    onVolumeChange((left / 10_000f).coerceIn(0f, 1f))
                }
                delay(500L)
                left -= 500L
            }
            onFinishPause()
            onVolumeChange(1f)
            _remainingMs.value = null
        }
    }

    fun enableEndOfTrack() {
        cancel(null)
        _endOfTrackMode.value = true
    }

    fun consumeEndOfTrack(): Boolean {
        return if (_endOfTrackMode.value) {
            _endOfTrackMode.value = false
            true
        } else {
            false
        }
    }

    fun cancel(onVolumeReset: ((Float) -> Unit)?) {
        timerJob?.cancel()
        timerJob = null
        _remainingMs.value = null
        _endOfTrackMode.value = false
        onVolumeReset?.invoke(1f)
    }
}
