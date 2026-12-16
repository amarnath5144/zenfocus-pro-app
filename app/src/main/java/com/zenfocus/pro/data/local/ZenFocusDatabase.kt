package com.zenfocus.pro.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FocusSessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ZenFocusDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        @Volatile
        private var INSTANCE: ZenFocusDatabase? = null

        fun getInstance(context: Context): ZenFocusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZenFocusDatabase::class.java,
                    "zenfocus_pro.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
