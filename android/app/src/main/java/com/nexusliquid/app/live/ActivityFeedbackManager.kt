package com.nexusliquid.app.live

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ActivityFeedbackStatus {
    INFO,
    SUCCESS,
    FAILURE
}

data class ActivityFeedbackEvent(
    val id: Long,
    val status: ActivityFeedbackStatus,
    val title: String,
    val message: String
)

/**
 * Pengelola notifikasi status proses aktivitas berhasil/gagal di dalam aplikasi.
 */
object ActivityFeedbackManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _currentFeedback = MutableStateFlow<ActivityFeedbackEvent?>(null)
    val currentFeedback: StateFlow<ActivityFeedbackEvent?> = _currentFeedback.asStateFlow()

    private var dismissJob: Job? = null
    private var seqId = 0L

    fun showSuccess(title: String, message: String, durationMs: Long = 3200L) {
        post(ActivityFeedbackStatus.SUCCESS, title, message, durationMs)
    }

    fun showFailure(title: String, message: String, durationMs: Long = 4200L) {
        post(ActivityFeedbackStatus.FAILURE, title, message, durationMs)
    }

    fun showInfo(title: String, message: String, durationMs: Long = 2800L) {
        post(ActivityFeedbackStatus.INFO, title, message, durationMs)
    }

    fun dismiss() {
        dismissJob?.cancel()
        _currentFeedback.value = null
    }

    private fun post(
        status: ActivityFeedbackStatus,
        title: String,
        message: String,
        durationMs: Long
    ) {
        dismissJob?.cancel()
        val id = ++seqId
        _currentFeedback.value = ActivityFeedbackEvent(
            id = id,
            status = status,
            title = title,
            message = message
        )
        dismissJob = scope.launch {
            delay(durationMs.coerceAtLeast(1500L))
            if (_currentFeedback.value?.id == id) {
                _currentFeedback.value = null
            }
        }
    }
}
