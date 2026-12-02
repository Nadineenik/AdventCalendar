
package com.nadinee.adventcalendar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AdventDayProgress::class],
    version = 1,
    exportSchema = false
)
abstract class AdventDatabase : RoomDatabase() {

    abstract fun adventDao(): AdventDao

    companion object {
        @Volatile
        private var instance: AdventDatabase? = null

        fun getInstance(context: Context): AdventDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AdventDatabase::class.java,
                    "advent_calendar.db"
                )
                    .build()
                    .also { instance = it }
            }
    }
}
