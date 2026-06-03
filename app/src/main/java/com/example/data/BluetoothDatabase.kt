package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [MacroEntity::class, TerminalLogEntity::class], version = 1, exportSchema = false)
abstract class BluetoothDatabase : RoomDatabase() {
    abstract val dao: BluetoothDao

    companion object {
        @Volatile
        private var INSTANCE: BluetoothDatabase? = null

        fun getInstance(context: Context): BluetoothDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BluetoothDatabase::class.java,
                    "bluetooth_terminal_db"
                )
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Prepopulate standard commands for IoT / hardware devices
                val defaultMacros = listOf(
                    MacroEntity(label = "💡 LED ON", command = "LED:ON\\n", colorHex = "#00FF66"),
                    MacroEntity(label = "🔌 LED OFF", command = "LED:OFF\\n", colorHex = "#FF3366"),
                    MacroEntity(label = "🌡️ Get Temp", command = "TEMP?\\n", colorHex = "#00E5FF"),
                    MacroEntity(label = "📊 Status", command = "STATUS\\n", colorHex = "#FFCC00"),
                    MacroEntity(label = "🚀 Reboot", command = "RESET\\n", colorHex = "#A800FF"),
                    MacroEntity(label = "⚡ Ping", command = "PING\\n", colorHex = "#FFFFFF")
                )
                
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = getInstance(context).dao
                    for (macro in defaultMacros) {
                        dao.insertMacro(macro)
                    }
                    dao.insertLog(
                        TerminalLogEntity(
                            message = "সিস্টেমঃ ব্লুটুথ সিরিয়াল অ্যাপে স্বাগতম! (Welcome to Serial Bluetooth App!)",
                            isRx = true,
                            isSystem = true
                        )
                    )
                }
            }
        }
    }
}
