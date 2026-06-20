package com.smscodereader.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface CodeHistoryDao {

    @Query("SELECT * FROM code_history ORDER BY timestamp DESC")
    fun getAll(): LiveData<List<CodeHistory>>

    @Query("SELECT * FROM code_history ORDER BY timestamp DESC")
    suspend fun getAllSync(): List<CodeHistory>

    @Insert
    suspend fun insert(history: CodeHistory): Long

    @Delete
    suspend fun delete(history: CodeHistory)

    @Query("DELETE FROM code_history")
    suspend fun deleteAll()

    @Query("DELETE FROM code_history WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOlderThan(beforeTimestamp: Long): Int
}
