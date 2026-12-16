package com.zenfocus.pro.data.model

enum class SanataniThemeMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    SACRED_OM(
        id = "sacred_om",
        title = "Sacred Om",
        subtitle = "Deep emerald obsidian & golden lotus aura"
    ),
    BAJRANGBALI(
        id = "bajrangbali",
        title = "Bajrangbali",
        subtitle = "Himalayan dawn & saffron strength"
    ),
    CUSTOM_GALLERY(
        id = "custom_gallery",
        title = "Custom Gallery",
        subtitle = "Your personal sanctuary wallpaper"
    );

    companion object {
        fun fromId(id: String?): SanataniThemeMode =
            entries.firstOrNull { it.id == id } ?: SACRED_OM
    }
}

enum class AmbientSound(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String
) {
    OM_CHANTING(
        id = "om_chanting",
        title = "Om Chanting (ॐ)",
        subtitle = "Resonant 136.1 Hz harmonic drone & breath swell",
        badge = "Default"
    ),
    GENTLE_RAIN(
        id = "gentle_rain",
        title = "Gentle Rain",
        subtitle = "Soft filtered monsoon rainfall",
        badge = "Rain"
    ),
    TIBETAN_BOWL(
        id = "tibetan_bowl",
        title = "Tibetan Singing Bowl",
        subtitle = "Warm 432 Hz bronze resonance chimes",
        badge = "432 Hz"
    ),
    FOREST_BREEZE(
        id = "forest_breeze",
        title = "Calm Forest Breeze",
        subtitle = "Tranquil mountain wind through pines",
        badge = "Nature"
    );

    companion object {
        fun fromId(id: String?): AmbientSound =
            entries.firstOrNull { it.id == id } ?: OM_CHANTING
    }
}

data class InstalledAppInfo(
    val packageName: String,
    val appName: String
)

data class GuardStatus(
    val accessibilityEnabled: Boolean = false,
    val overlayEnabled: Boolean = false,
    val batteryOptimizationIgnored: Boolean = false,
    val deviceAdminEnabled: Boolean = false,
    val notificationsGranted: Boolean = true
)

data class ActiveSessionSnapshot(
    val isActive: Boolean = false,
    val durationMinutes: Int = 25,
    val startedAtMillis: Long = 0L,
    val endTimeMillis: Long = 0L,
    val blocksTriggered: Int = 0
)
