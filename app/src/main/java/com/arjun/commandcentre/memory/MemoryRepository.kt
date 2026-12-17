package com.arjun.commandcentre.memory

import kotlinx.coroutines.flow.Flow

class MemoryRepository(private val dao: MemoryDao) {
    fun observeNonSensitiveMemories(): Flow<List<MemoryEntity>> = dao.observeUsableMemory()
    suspend fun save(item: MemoryEntity) {
        require(!item.isSensitive) { "Sensitive memories require a separate explicit-consent flow." }
        dao.upsert(item)
    }
    suspend fun delete(id: String) = dao.deleteById(id)
    suspend fun deleteAll() = dao.deleteAll()
}
