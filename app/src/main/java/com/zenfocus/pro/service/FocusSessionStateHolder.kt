package com.zenfocus.pro.service

import com.zenfocus.pro.data.model.AmbientSound
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LiveFocusState(
    val isActive: Boolean = false,
    val durationMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val startedAtMillis: Long = 0L,
    val endTimeMillis: Long = 0L,
    val blocksTriggered: Int = 0,
    val blockedPackages: Set<String> = emptySet(),
    val activeSound: AmbientSound = AmbientSound.OM_CHANTING,
    val isSoundPlaying: Boolean = false,
    val isPreviewPlaying: Boolean = false,
    val lastCompletedAtMillis: Long = 0L
)

/**
 * Shared process-local state holder so FocusSessionService, AccessibilityService,
 * and Compose ViewModels stay synchronized instantaneously with zero IPC overhead.
 */
object FocusSessionStateHolder {
    private val _state = MutableStateFlow(LiveFocusState())
    val state: StateFlow<LiveFocusState> = _state.asStateFlow()

    fun isFocusActive(): Boolean = _state.value.isActive

    fun isPackageBlocked(packageName: String): Boolean {
        val current = _state.value
        return current.isActive && current.blockedPackages.contains(packageName)
    }

    fun updateBlockedPackages(packages: Set<String>) {
        _state.update { it.copy(blockedPackages = packages) }
    }

    fun updateActiveSound(sound: AmbientSound) {
        _state.update { it.copy(activeSound = sound) }
    }

    fun startSession(
        durationMinutes: Int,
        startedAtMillis: Long,
        endTimeMillis: Long,
        sound: AmbientSound,
        soundPlaying: Boolean,
        initialBlocks: Int = 0
    ) {
        val remaining = ((endTimeMillis - System.currentTimeMillis()) / 1000L)
            .toInt()
            .coerceAtLeast(0)
        _state.update {
            it.copy(
                isActive = true,
                durationMinutes = durationMinutes,
                remainingSeconds = remaining,
                startedAtMillis = startedAtMillis,
                endTimeMillis = endTimeMillis,
                blocksTriggered = initialBlocks,
                activeSound = sound,
                isSoundPlaying = soundPlaying,
                isPreviewPlaying = false
            )
        }
    }

    fun updateRemainingSeconds(seconds: Int) {
        _state.update { it.copy(remainingSeconds = seconds.coerceAtLeast(0)) }
    }

    fun updateSoundPlaying(playing: Boolean, isPreview: Boolean = false) {
        _state.update {
            it.copy(
                isSoundPlaying = playing,
                isPreviewPlaying = isPreview
            )
        }
    }

    fun incrementBlocksTriggered() {
        _state.update { it.copy(blocksTriggered = it.blocksTriggered + 1) }
    }

    fun completeSession(selectedDurationMinutes: Int) {
        _state.update {
            it.copy(
                isActive = false,
                durationMinutes = selectedDurationMinutes,
                remainingSeconds = selectedDurationMinutes * 60,
                startedAtMillis = 0L,
                endTimeMillis = 0L,
                blocksTriggered = 0,
                isSoundPlaying = false,
                isPreviewPlaying = false,
                lastCompletedAtMillis = System.currentTimeMillis()
            )
        }
    }
}
