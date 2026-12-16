package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        ExerciseEntity::class,
        PersonalRecordEntity::class,
        WeightEntryEntity::class,
        StreakDayEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RepCraftDatabase : RoomDatabase() {
    abstract fun repCraftDao(): RepCraftDao

    companion object {
        @Volatile
        private var INSTANCE: RepCraftDatabase? = null

        fun getInstance(context: Context): RepCraftDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RepCraftDatabase::class.java,
                    "repcraft_local.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
