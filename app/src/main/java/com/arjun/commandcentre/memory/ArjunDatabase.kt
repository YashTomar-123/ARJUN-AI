package com.arjun.commandcentre.memory

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MemoryEntity::class], version = 1, exportSchema = false)
abstract class ArjunDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
}
