package com.example.data.local

import com.example.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MessageRepository(private val dao: ChatMessageDao) {
    val messages: Flow<List<ChatMessage>> = dao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun saveMessage(message: ChatMessage): Long {
        return dao.insert(ChatMessageEntity.fromDomain(message))
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
