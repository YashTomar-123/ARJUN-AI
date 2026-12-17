package com.arjun.commandcentre

import android.content.Context
import androidx.room.Room
import com.arjun.commandcentre.memory.ArjunDatabase
import com.arjun.commandcentre.memory.MemoryRepository
import com.arjun.commandcentre.settings.ModePreferences

class ArjunAppContainer(context: Context) {
    private val database = Room.databaseBuilder(
        context.applicationContext,
        ArjunDatabase::class.java,
        "arjun-memory.db"
    ).build()

    val memoryRepository = MemoryRepository(database.memoryDao())
    val modePreferences = ModePreferences(context.applicationContext)
}
