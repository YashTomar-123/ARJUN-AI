package com.arjun.commandcentre.memory

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assistant_memory")
data class MemoryEntity(
    @PrimaryKey val id: String,
    val category: String,
    val content: String,
    val createdAtEpochMs: Long,
    val isSensitive: Boolean = false
)
