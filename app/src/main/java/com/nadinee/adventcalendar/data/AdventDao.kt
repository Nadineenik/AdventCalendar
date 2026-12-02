package com.nadinee.adventcalendar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AdventDao {
    @Query("SELECT * FROM advent_day_progress ORDER BY day ASC")
    fun observeAllProgress(): Flow<List<AdventDayProgress>>

    @Query("SELECT COUNT(*) FROM advent_day_progress")
    suspend fun countRows(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AdventDayProgress>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(item: AdventDayProgress)

    @Query("SELECT * FROM advent_day_progress WHERE day = :day LIMIT 1")
    suspend fun getDay(day: Int): AdventDayProgress?

    @Query("DELETE FROM advent_day_progress")
    suspend fun clearAll()
}
