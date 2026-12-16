package com.zenfocus.pro.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val durationMinutes: Int,
    val startedAtMillis: Long,
    val completedAtMillis: Long,
    val soundId: String,
    val themeId: String,
    val blocksTriggered: Int
)
