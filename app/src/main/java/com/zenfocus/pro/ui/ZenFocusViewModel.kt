package com.zenfocus.pro.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zenfocus.pro.data.local.FocusSessionEntity
import com.zenfocus.pro.data.local.ZenFocusDatabase
import com.zenfocus.pro.data.model.AmbientSound
import com.zenfocus.pro.data.model.GuardStatus
import com.zenfocus.pro.data.model.InstalledAppInfo
import com.zenfocus.pro.data.model.SanataniThemeMode
import com.zenfocus.pro.data.preferences.ZenPreferencesRepository
import com.zenfocus.pro.service.FocusSessionService
import com.zenfocus.pro.service.FocusSessionStateHolder
import com.zenfocus.pro.service.GuardStatusHelper
import com.zenfocus.pro.service.LiveFocusState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DailyFocusPoint(
    val dayLabel: String,
    val minutes: Int
)

data class InsightsUiState(
    val totalMinutes: Int = 0,
    val totalSessions: Int = 0,
    val totalBlocksPrevented: Int = 0,
    val currentStreakDays: Int = 0,
    val last7Days: List<DailyFocusPoint> = emptyList(),
    val recentSessions: List<FocusSessionEntity> = emptyList()
)

class ZenFocusViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferences = ZenPreferencesRepository(appContext)
    private val sessionDao = ZenFocusDatabase.getInstance(appContext).focusSessionDao()

    val liveFocusState: StateFlow<LiveFocusState> = FocusSessionStateHolder.state

    val selectedDurationMinutes: StateFlow<Int> = preferences.selectedDurationMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 25)

    val selectedSound: StateFlow<AmbientSound> = preferences.selectedSound
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AmbientSound.OM_CHANTING)

    val isSoundEnabled: StateFlow<Boolean> = preferences.isSoundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val soundVolume: StateFlow<Float> = preferences.soundVolume
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.72f)

    val selectedThemeMode: StateFlow<SanataniThemeMode> = preferences.selectedThemeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SanataniThemeMode.SACRED_OM)

    val backgroundDimness: StateFlow<Float> = preferences.backgroundDimness
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.55f)

    val customBackgroundPath: StateFlow<String?> = preferences.customBackgroundPath
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val blockedPackages: StateFlow<Set<String>> = preferences.blockedPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(true)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _guardStatus = MutableStateFlow(GuardStatusHelper.readGuardStatus(appContext))
    val guardStatus: StateFlow<GuardStatus> = _guardStatus.asStateFlow()

    val insightsState: StateFlow<InsightsUiState> = combine(
        sessionDao.observeTotalMinutes(),
        sessionDao.observeSessionCount(),
        sessionDao.observeTotalBlocksPrevented(),
        sessionDao.observeAllSessions()
    ) { totalMinutes, totalCount, totalBlocks, allSessions ->
        buildInsights(
            totalMinutes = totalMinutes,
            totalCount = totalCount,
            totalBlocks = totalBlocks,
            allSessions = allSessions
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), InsightsUiState())

    init {
        viewModelScope.launch {
            preferences.blockedPackages.collect { blocked ->
                FocusSessionStateHolder.updateBlockedPackages(blocked)
            }
        }
        viewModelScope.launch {
            preferences.selectedSound.collect { sound ->
                if (!FocusSessionStateHolder.isFocusActive() && !FocusSessionStateHolder.state.value.isPreviewPlaying) {
                    FocusSessionStateHolder.updateActiveSound(sound)
                }
            }
        }
        viewModelScope.launch {
            preferences.activeSessionSnapshot.collect { snapshot ->
                if (snapshot.isActive &&
                    snapshot.endTimeMillis > System.currentTimeMillis() &&
                    !FocusSessionStateHolder.isFocusActive()
                ) {
                    // Recover running service after process death
                    FocusSessionService.startSession(appContext, snapshot.durationMinutes)
                }
            }
        }
        refreshInstalledApps()
        refreshGuardStatus()
    }

    fun refreshGuardStatus() {
        _guardStatus.value = GuardStatusHelper.readGuardStatus(appContext)
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            val apps = withContext(Dispatchers.IO) {
                GuardStatusHelper.queryLaunchableApps(appContext)
            }
            _installedApps.value = apps
            _isLoadingApps.value = false
        }
    }

    fun selectDuration(minutes: Int) {
        if (FocusSessionStateHolder.isFocusActive()) return
        viewModelScope.launch {
            preferences.setSelectedDuration(minutes)
        }
    }

    fun startFocusSession() {
        if (FocusSessionStateHolder.isFocusActive()) return
        val duration = selectedDurationMinutes.value.coerceIn(1, 240)
        FocusSessionService.startSession(appContext, duration)
    }

    fun selectSound(sound: AmbientSound) {
        viewModelScope.launch {
            preferences.setSelectedSound(sound)
            FocusSessionService.updateSound(appContext, sound)
        }
    }

    fun toggleSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setSoundEnabled(enabled)
            FocusSessionService.toggleSound(appContext)
        }
    }

    fun setSoundVolume(volume: Float) {
        viewModelScope.launch {
            preferences.setSoundVolume(volume)
            FocusSessionService.setVolume(appContext, volume)
        }
    }

    fun togglePreviewSound(sound: AmbientSound) {
        if (FocusSessionStateHolder.isFocusActive()) {
            selectSound(sound)
            return
        }
        val live = liveFocusState.value
        if (live.isPreviewPlaying && live.activeSound == sound) {
            FocusSessionService.stopPreview(appContext)
        } else {
            viewModelScope.launch {
                preferences.setSelectedSound(sound)
                FocusSessionService.previewSound(appContext, sound)
            }
        }
    }

    fun stopPreviewIfActive() {
        if (!FocusSessionStateHolder.isFocusActive() && liveFocusState.value.isPreviewPlaying) {
            FocusSessionService.stopPreview(appContext)
        }
    }

    fun selectThemeMode(mode: SanataniThemeMode) {
        viewModelScope.launch {
            preferences.setThemeMode(mode)
        }
    }

    fun setBackgroundDimness(dimness: Float) {
        viewModelScope.launch {
            preferences.setBackgroundDimness(dimness)
        }
    }

    fun importCustomBackground(uri: Uri) {
        viewModelScope.launch {
            preferences.copyGalleryImageToInternalStorage(uri)
        }
    }

    fun toggleAppBlocked(packageName: String, blocked: Boolean) {
        viewModelScope.launch {
            preferences.setPackageBlocked(packageName, blocked)
        }
    }

    private fun buildInsights(
        totalMinutes: Int,
        totalCount: Int,
        totalBlocks: Int,
        allSessions: List<FocusSessionEntity>
    ): InsightsUiState {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val minutesByDate = allSessions.groupBy { entity ->
            Instant.ofEpochMilli(entity.completedAtMillis).atZone(zone).toLocalDate()
        }.mapValues { (_, list) -> list.sumOf { it.durationMinutes } }

        val last7Days = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val label = date.dayOfWeek.name.take(3).lowercase()
                .replaceFirstChar { it.uppercase() }
            DailyFocusPoint(
                dayLabel = label,
                minutes = minutesByDate[date] ?: 0
            )
        }

        var streak = 0
        var cursor = if ((minutesByDate[today] ?: 0) > 0) today else today.minusDays(1)
        while ((minutesByDate[cursor] ?: 0) > 0) {
            streak++
            cursor = cursor.minusDays(1)
        }

        return InsightsUiState(
            totalMinutes = totalMinutes,
            totalSessions = totalCount,
            totalBlocksPrevented = totalBlocks,
            currentStreakDays = streak,
            last7Days = last7Days,
            recentSessions = allSessions.take(15)
        )
    }
}
