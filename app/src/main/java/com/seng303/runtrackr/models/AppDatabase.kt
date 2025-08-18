package com.seng303.runtrackr.models

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Run::class, Goal::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun runDao(): RunDAO
    abstract fun goalDao(): GoalDAO

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            if(Instance == null) {
                Instance = Room.databaseBuilder(context, AppDatabase::class.java, "runtrackr_database")
                    .build()
            }
            return Instance!!
        }
    }
}
