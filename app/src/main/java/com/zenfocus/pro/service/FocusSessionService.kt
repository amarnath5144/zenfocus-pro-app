package com.zenfocus.pro.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.zenfocus.pro.MainActivity
import com.zenfocus.pro.R
import com.zenfocus.pro.audio.AmbientAudioSynthesizer
import com.zenfocus.pro.data.local.FocusSessionEntity
import com.zenfocus.pro.data.local.ZenFocusDatabase
import com.zenfocus.pro.data.model.AmbientSound
import com.zenfocus.pro.data.preferences.ZenPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FocusSessionService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var preferences: ZenPreferencesRepository
    private lateinit var synthesizer: AmbientAudioSynthesizer
    private var timerJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        preferences = ZenPreferencesRepository(applicationContext)
        synthesizer = AmbientAudioSynthesizer()
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_SESSION -> {
                val durationMinutes = intent.getIntExtra(EXTRA_DURATION_MINUTES, 25).coerceIn(1, 240)
                startNewSession(durationMinutes)
            }

            ACTION_UPDATE_SOUND -> {
                val soundId = intent.getStringExtra(EXTRA_SOUND_ID)
                val sound = AmbientSound.fromId(soundId)
                serviceScope.launch {
                    val enabled = preferences.isSoundEnabled.first()
                    val volume = preferences.soundVolume.first()
                    FocusSessionStateHolder.updateActiveSound(sound)
                    if (FocusSessionStateHolder.isFocusActive() && enabled) {
                        synthesizer.start(sound, volume)
                        FocusSessionStateHolder.updateSoundPlaying(true, isPreview = false)
                        updateOngoingNotification()
                    } else if (FocusSessionStateHolder.state.value.isPreviewPlaying) {
                        synthesizer.start(sound, volume)
                        FocusSessionStateHolder.updateSoundPlaying(true, isPreview = true)
                    }
                }
            }

            ACTION_TOGGLE_SOUND -> {
                serviceScope.launch {
                    val enabled = preferences.isSoundEnabled.first()
                    val sound = preferences.selectedSound.first()
                    val volume = preferences.soundVolume.first()
                    if (FocusSessionStateHolder.isFocusActive()) {
                        if (enabled) {
                            synthesizer.start(sound, volume)
                            FocusSessionStateHolder.updateSoundPlaying(true, isPreview = false)
                        } else {
                            synthesizer.stop()
                            FocusSessionStateHolder.updateSoundPlaying(false, isPreview = false)
                        }
                        updateOngoingNotification()
                    }
                }
            }

            ACTION_SET_VOLUME -> {
                val volume = intent.getFloatExtra(EXTRA_VOLUME, 0.72f)
                synthesizer.setVolume(volume)
            }

            ACTION_PREVIEW_SOUND -> {
                if (!FocusSessionStateHolder.isFocusActive()) {
                    val sound = AmbientSound.fromId(intent.getStringExtra(EXTRA_SOUND_ID))
                    serviceScope.launch {
                        val volume = preferences.soundVolume.first()
                        FocusSessionStateHolder.updateActiveSound(sound)
                        synthesizer.start(sound, volume)
                        FocusSessionStateHolder.updateSoundPlaying(true, isPreview = true)
                        promoteToForeground(
                            buildNotification(
                                title = "Sound Preview • ${sound.title}",
                                content = "Tap Sounds tab to pause or select for focus"
                            )
                        )
                    }
                }
            }

            ACTION_STOP_PREVIEW -> {
                if (!FocusSessionStateHolder.isFocusActive()) {
                    synthesizer.stop()
                    FocusSessionStateHolder.updateSoundPlaying(false, isPreview = false)
                    stopForegroundCompat()
                    stopSelf()
                }
            }

            null -> {
                // Sticky restart recovery if OS killed service mid-session
                serviceScope.launch {
                    val snapshot = preferences.activeSessionSnapshot.first()
                    if (snapshot.isActive && snapshot.endTimeMillis > System.currentTimeMillis()) {
                        resumeSession(
                            durationMinutes = snapshot.durationMinutes,
                            startedAtMillis = snapshot.startedAtMillis,
                            endTimeMillis = snapshot.endTimeMillis,
                            blocksTriggered = snapshot.blocksTriggered
                        )
                    } else {
                        if (snapshot.isActive) {
                            finishSessionRecord(
                                durationMinutes = snapshot.durationMinutes,
                                startedAtMillis = snapshot.startedAtMillis,
                                blocksTriggered = snapshot.blocksTriggered
                            )
                        }
                        stopSelf()
                    }
                }
            }
        }
        return START_STICKY
    }

    private fun startNewSession(durationMinutes: Int) {
        serviceScope.launch {
            val now = System.currentTimeMillis()
            val endTime = now + durationMinutes * 60_000L
            val sound = preferences.selectedSound.first()
            val soundEnabled = preferences.isSoundEnabled.first()
            val volume = preferences.soundVolume.first()
            val blocked = preferences.blockedPackages.first()

            FocusSessionStateHolder.updateBlockedPackages(blocked)
            preferences.saveActiveSession(
                isActive = true,
                durationMinutes = durationMinutes,
                startedAtMillis = now,
                endTimeMillis = endTime,
                blocksTriggered = 0
            )

            FocusSessionStateHolder.startSession(
                durationMinutes = durationMinutes,
                startedAtMillis = now,
                endTimeMillis = endTime,
                sound = sound,
                soundPlaying = soundEnabled,
                initialBlocks = 0
            )

            if (soundEnabled) {
                synthesizer.start(sound, volume)
            } else {
                synthesizer.stop()
            }

            promoteToForeground(
                buildNotification(
                    title = "ZenFocus Pro • Focus Active",
                    content = formatRemainingLine(durationMinutes * 60, sound, soundEnabled)
                )
            )
            startCountdownLoop(durationMinutes, now, endTime)
        }
    }

    private fun resumeSession(
        durationMinutes: Int,
        startedAtMillis: Long,
        endTimeMillis: Long,
        blocksTriggered: Int
    ) {
        serviceScope.launch {
            val sound = preferences.selectedSound.first()
            val soundEnabled = preferences.isSoundEnabled.first()
            val volume = preferences.soundVolume.first()
            val blocked = preferences.blockedPackages.first()

            FocusSessionStateHolder.updateBlockedPackages(blocked)
            FocusSessionStateHolder.startSession(
                durationMinutes = durationMinutes,
                startedAtMillis = startedAtMillis,
                endTimeMillis = endTimeMillis,
                sound = sound,
                soundPlaying = soundEnabled,
                initialBlocks = blocksTriggered
            )

            if (soundEnabled) {
                synthesizer.start(sound, volume)
            }
            val remSec = ((endTimeMillis - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
            promoteToForeground(
                buildNotification(
                    title = "ZenFocus Pro • Focus Active",
                    content = formatRemainingLine(remSec, sound, soundEnabled)
                )
            )
            startCountdownLoop(durationMinutes, startedAtMillis, endTimeMillis)
        }
    }

    private fun startCountdownLoop(
        durationMinutes: Int,
        startedAtMillis: Long,
        endTimeMillis: Long
    ) {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val remainingMs = endTimeMillis - now
                if (remainingMs <= 0L) {
                    val blocks = FocusSessionStateHolder.state.value.blocksTriggered
                    finishSessionRecord(durationMinutes, startedAtMillis, blocks)
                    break
                }
                val remainingSec = ((remainingMs + 999L) / 1000L).toInt()
                FocusSessionStateHolder.updateRemainingSeconds(remainingSec)
                updateOngoingNotification()
                delay(1000L)
            }
        }
    }

    private suspend fun finishSessionRecord(
        durationMinutes: Int,
        startedAtMillis: Long,
        blocksTriggered: Int
    ) {
        synthesizer.stop()
        val soundId = preferences.selectedSound.first().id
        val themeId = preferences.selectedThemeMode.first().id
        val selectedDefaultDuration = preferences.selectedDurationMinutes.first()

        ZenFocusDatabase.getInstance(applicationContext).focusSessionDao().insertSession(
            FocusSessionEntity(
                durationMinutes = durationMinutes,
                startedAtMillis = startedAtMillis,
                completedAtMillis = System.currentTimeMillis(),
                soundId = soundId,
                themeId = themeId,
                blocksTriggered = blocksTriggered
            )
        )

        preferences.saveActiveSession(
            isActive = false,
            durationMinutes = selectedDefaultDuration,
            startedAtMillis = 0L,
            endTimeMillis = 0L,
            blocksTriggered = 0
        )

        FocusSessionStateHolder.completeSession(selectedDefaultDuration)
        showCompletionNotification(durationMinutes)
        stopForegroundCompat()
        stopSelf()
    }

    private fun promoteToForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateOngoingNotification() {
        val state = FocusSessionStateHolder.state.value
        if (!state.isActive) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = buildNotification(
            title = "ZenFocus Pro • Stay Anchored",
            content = formatRemainingLine(
                state.remainingSeconds,
                state.activeSound,
                state.isSoundPlaying
            )
        )
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun showCompletionNotification(durationMinutes: Int) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = buildNotification(
            title = "Sankalpa Complete",
            content = "Completed $durationMinutes min of serene deep focus."
        )
        manager.notify(COMPLETION_NOTIFICATION_ID, notification)
    }

    private fun buildNotification(title: String, content: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(content)
            .setContentIntent(pendingIntent)
            .setOngoing(FocusSessionStateHolder.isFocusActive())
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    private fun formatRemainingLine(
        remainingSeconds: Int,
        sound: AmbientSound,
        soundPlaying: Boolean
    ): String {
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        val timeText = String.format("%02d:%02d", mins, secs)
        return if (soundPlaying) {
            "$timeText remaining • ${sound.title}"
        } else {
            "$timeText remaining • Silent mode"
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_desc)
            setShowBadge(false)
        }
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    private fun stopForegroundCompat() {
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        timerJob?.cancel()
        synthesizer.release()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "zenfocus_session_channel"
        const val NOTIFICATION_ID = 1001
        const val COMPLETION_NOTIFICATION_ID = 1002

        const val ACTION_START_SESSION = "com.zenfocus.pro.action.START_SESSION"
        const val ACTION_UPDATE_SOUND = "com.zenfocus.pro.action.UPDATE_SOUND"
        const val ACTION_TOGGLE_SOUND = "com.zenfocus.pro.action.TOGGLE_SOUND"
        const val ACTION_SET_VOLUME = "com.zenfocus.pro.action.SET_VOLUME"
        const val ACTION_PREVIEW_SOUND = "com.zenfocus.pro.action.PREVIEW_SOUND"
        const val ACTION_STOP_PREVIEW = "com.zenfocus.pro.action.STOP_PREVIEW"

        const val EXTRA_DURATION_MINUTES = "extra_duration_minutes"
        const val EXTRA_SOUND_ID = "extra_sound_id"
        const val EXTRA_VOLUME = "extra_volume"

        fun startSession(context: Context, durationMinutes: Int) {
            val intent = Intent(context, FocusSessionService::class.java).apply {
                action = ACTION_START_SESSION
                putExtra(EXTRA_DURATION_MINUTES, durationMinutes)
            }
            context.startForegroundService(intent)
        }

        fun updateSound(context: Context, sound: AmbientSound) {
            val intent = Intent(context, FocusSessionService::class.java).apply {
                action = ACTION_UPDATE_SOUND
                putExtra(EXTRA_SOUND_ID, sound.id)
            }
            context.startService(intent)
        }

        fun toggleSound(context: Context) {
            val intent = Intent(context, FocusSessionService::class.java).apply {
                action = ACTION_TOGGLE_SOUND
            }
            context.startService(intent)
        }

        fun setVolume(context: Context, volume: Float) {
            val intent = Intent(context, FocusSessionService::class.java).apply {
                action = ACTION_SET_VOLUME
                putExtra(EXTRA_VOLUME, volume)
            }
            context.startService(intent)
        }

        fun previewSound(context: Context, sound: AmbientSound) {
            val intent = Intent(context, FocusSessionService::class.java).apply {
                action = ACTION_PREVIEW_SOUND
                putExtra(EXTRA_SOUND_ID, sound.id)
            }
            context.startForegroundService(intent)
        }

        fun stopPreview(context: Context) {
            val intent = Intent(context, FocusSessionService::class.java).apply {
                action = ACTION_STOP_PREVIEW
            }
            context.startService(intent)
        }
    }
}
