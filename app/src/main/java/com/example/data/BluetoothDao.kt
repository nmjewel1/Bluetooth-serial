package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BluetoothDao {
    // Macros
    @Query("SELECT * FROM macros ORDER BY id ASC")
    fun getAllMacrosFlow(): Flow<List<MacroEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMacro(macro: MacroEntity)

    @Update
    suspend fun updateMacro(macro: MacroEntity)

    @Delete
    suspend fun deleteMacro(macro: MacroEntity)

    // Terminal Logs
    @Query("SELECT * FROM terminal_logs ORDER BY timestamp ASC LIMIT 500")
    fun getAllLogsFlow(): Flow<List<TerminalLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: TerminalLogEntity)

    @Query("DELETE FROM terminal_logs")
    suspend fun clearAllLogs()
}
