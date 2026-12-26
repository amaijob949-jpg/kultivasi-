package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SaveSlotEntity::class], version = 1, exportSchema = false)
abstract class XianxiaDatabase : RoomDatabase() {
    abstract fun saveDao(): SaveDao

    companion object {
        @Volatile
        private var instance: XianxiaDatabase? = null

        fun getInstance(context: Context): XianxiaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    XianxiaDatabase::class.java,
                    "xianxia_immortality.db",
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
