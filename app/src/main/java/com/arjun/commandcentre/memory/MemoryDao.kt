package com.arjun.commandcentre.memory

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Query("SELECT * FROM assistant_memory WHERE isSensitive = 0 ORDER BY createdAtEpochMs DESC")
    fun observeUsableMemory(): Flow<List<MemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MemoryEntity)

    @Query("DELETE FROM assistant_memory WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM assistant_memory")
    suspend fun deleteAll()
}
