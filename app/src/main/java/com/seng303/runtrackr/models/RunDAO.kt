package com.seng303.runtrackr.models

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RunDAO {

    @Query("SELECT * FROM runs ORDER BY dateTime DESC")
    fun getAllRuns(): Flow<List<Run>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: Run)

    @Delete
    suspend fun deleteRun(run: Run)

    @Query("DELETE FROM runs")
    suspend fun clearAllRuns()

    @Query("SELECT * FROM runs WHERE id = :id LIMIT 1")
    suspend fun getRunById(id: Int): Run?
}
