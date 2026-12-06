package com.jijiaban.overtime.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Query("SELECT * FROM overtime_records ORDER BY date ASC")
    fun observeAll(): Flow<List<OvertimeRecord>>

    @Query("SELECT * FROM overtime_records WHERE date = :epochDay LIMIT 1")
    suspend fun findByDate(epochDay: Long): OvertimeRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: OvertimeRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<OvertimeRecord>)

    @Query("SELECT * FROM overtime_records ORDER BY date ASC")
    suspend fun getAll(): List<OvertimeRecord>

    @Query("DELETE FROM overtime_records WHERE date = :epochDay")
    suspend fun deleteByDate(epochDay: Long)
}
