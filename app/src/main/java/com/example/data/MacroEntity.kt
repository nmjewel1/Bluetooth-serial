package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "macros")
data class MacroEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val command: String,
    val colorHex: String = "#00FF66", // Default cyan/green terminal accent
    val isHexMode: Boolean = false
)
