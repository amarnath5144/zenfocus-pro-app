package com.zenfocus.pro.data.preferences

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zenfocus.pro.data.model.ActiveSessionSnapshot
import com.zenfocus.pro.data.model.AmbientSound
import com.zenfocus.pro.data.model.SanataniThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.zenDataStore: DataStore<Preferences> by preferencesDataStore(name = "zenfocus_prefs")

class ZenPreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_DURATION = intPreferencesKey("selected_duration_minutes")
        val SELECTED_SOUND = stringPreferencesKey("selected_sound_id")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val SELECTED_THEME = stringPreferencesKey("selected_theme_id")
        val BACKGROUND_DIMNESS = floatPreferencesKey("background_dimness")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val BLOCKED_PACKAGES = stringSetPreferencesKey("blocked_packages")

        val SESSION_ACTIVE = booleanPreferencesKey("session_active")
        val SESSION_DURATION = intPreferencesKey("session_duration_minutes")
        val SESSION_STARTED_AT = longPreferencesKey("session_started_at")
        val SESSION_END_AT = longPreferencesKey("session_end_at")
        val SESSION_BLOCKS = intPreferencesKey("session_blocks_triggered")
    }

    val selectedDurationMinutes: Flow<Int> = context.zenDataStore.data.map { prefs ->
        prefs[Keys.SELECTED_DURATION] ?: 25
    }

    val selectedSound: Flow<AmbientSound> = context.zenDataStore.data.map { prefs ->
        AmbientSound.fromId(prefs[Keys.SELECTED_SOUND])
    }

    val isSoundEnabled: Flow<Boolean> = context.zenDataStore.data.map { prefs ->
        prefs[Keys.SOUND_ENABLED] ?: true
    }

    val soundVolume: Flow<Float> = context.zenDataStore.data.map { prefs ->
        (prefs[Keys.SOUND_VOLUME] ?: 0.72f).coerceIn(0f, 1f)
    }

    val selectedThemeMode: Flow<SanataniThemeMode> = context.zenDataStore.data.map { prefs ->
        SanataniThemeMode.fromId(prefs[Keys.SELECTED_THEME])
    }

    val backgroundDimness: Flow<Float> = context.zenDataStore.data.map { prefs ->
        (prefs[Keys.BACKGROUND_DIMNESS] ?: 0.55f).coerceIn(0.15f, 0.88f)
    }

    val customBackgroundPath: Flow<String?> = context.zenDataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_BG_PATH]?.takeIf { File(it).exists() }
    }

    val blockedPackages: Flow<Set<String>> = context.zenDataStore.data.map { prefs ->
        prefs[Keys.BLOCKED_PACKAGES] ?: emptySet()
    }

    val activeSessionSnapshot: Flow<ActiveSessionSnapshot> = context.zenDataStore.data.map { prefs ->
        ActiveSessionSnapshot(
            isActive = prefs[Keys.SESSION_ACTIVE] ?: false,
            durationMinutes = prefs[Keys.SESSION_DURATION] ?: (prefs[Keys.SELECTED_DURATION] ?: 25),
            startedAtMillis = prefs[Keys.SESSION_STARTED_AT] ?: 0L,
            endTimeMillis = prefs[Keys.SESSION_END_AT] ?: 0L,
            blocksTriggered = prefs[Keys.SESSION_BLOCKS] ?: 0
        )
    }

    suspend fun setSelectedDuration(minutes: Int) {
        context.zenDataStore.edit { it[Keys.SELECTED_DURATION] = minutes }
    }

    suspend fun setSelectedSound(sound: AmbientSound) {
        context.zenDataStore.edit { it[Keys.SELECTED_SOUND] = sound.id }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.zenDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.zenDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setThemeMode(mode: SanataniThemeMode) {
        context.zenDataStore.edit { it[Keys.SELECTED_THEME] = mode.id }
    }

    suspend fun setBackgroundDimness(dimness: Float) {
        context.zenDataStore.edit { it[Keys.BACKGROUND_DIMNESS] = dimness.coerceIn(0.15f, 0.88f) }
    }

    suspend fun setPackageBlocked(packageName: String, blocked: Boolean) {
        context.zenDataStore.edit { prefs ->
            val current = prefs[Keys.BLOCKED_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (blocked) current.add(packageName) else current.remove(packageName)
            prefs[Keys.BLOCKED_PACKAGES] = current
        }
    }

    suspend fun saveActiveSession(
        isActive: Boolean,
        durationMinutes: Int,
        startedAtMillis: Long,
        endTimeMillis: Long,
        blocksTriggered: Int
    ) {
        context.zenDataStore.edit { prefs ->
            prefs[Keys.SESSION_ACTIVE] = isActive
            prefs[Keys.SESSION_DURATION] = durationMinutes
            prefs[Keys.SESSION_STARTED_AT] = startedAtMillis
            prefs[Keys.SESSION_END_AT] = endTimeMillis
            prefs[Keys.SESSION_BLOCKS] = blocksTriggered
        }
    }

    suspend fun incrementActiveSessionBlocks() {
        context.zenDataStore.edit { prefs ->
            val current = prefs[Keys.SESSION_BLOCKS] ?: 0
            prefs[Keys.SESSION_BLOCKS] = current + 1
        }
    }

    suspend fun copyGalleryImageToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            val maxDim = 1440
            var sampleSize = 1
            while ((boundsOptions.outWidth / sampleSize) > maxDim ||
                (boundsOptions.outHeight / sampleSize) > maxDim
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }

            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@withContext null

            val destFile = File(context.filesDir, "custom_sanctuary_bg.jpg")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            bitmap.recycle()

            context.zenDataStore.edit { prefs ->
                prefs[Keys.CUSTOM_BG_PATH] = destFile.absolutePath
                prefs[Keys.SELECTED_THEME] = SanataniThemeMode.CUSTOM_GALLERY.id
            }
            destFile.absolutePath
        }.getOrNull()
    }
}
