package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "terminal_logs")
data class TerminalLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String,
    val isRx: Boolean, // True for received (RX), False for sent (TX)
    val isSystem: Boolean = false // System messages like "Connected", "Connection Failed", etc.
)
