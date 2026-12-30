package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AlexEmotion
import com.example.model.ChatMessage
import com.example.model.MessageRole

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val role: String,
    val text: String,
    val emotion: String,
    val languageCode: String,
    val timestamp: Long,
    val isSampleResponse: Boolean = false,
) {
    fun toDomain(): ChatMessage = ChatMessage(
        id = id,
        role = runCatching { MessageRole.valueOf(role) }.getOrDefault(MessageRole.ALEX),
        text = text,
        emotion = runCatching { AlexEmotion.valueOf(emotion) }.getOrDefault(AlexEmotion.IDLE),
        languageCode = languageCode,
        timestamp = timestamp,
        isSampleResponse = isSampleResponse,
    )

    companion object {
        fun fromDomain(message: ChatMessage): ChatMessageEntity = ChatMessageEntity(
            id = message.id,
            role = message.role.name,
            text = message.text,
            emotion = message.emotion.name,
            languageCode = message.languageCode,
            timestamp = message.timestamp,
            isSampleResponse = message.isSampleResponse,
        )
    }
}
