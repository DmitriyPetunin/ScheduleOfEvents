package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.dto.ChatMessageDto
import ru.kpfu.itis.tomatoevents.entity.ChatMessage
import ru.kpfu.itis.tomatoevents.repository.ChatMessageRepository
import java.util.*

@Service
class ChatMessageService(
    private val chatMessageRepository: ChatMessageRepository
) {

    @Transactional
    fun saveMessage(dto: ChatMessageDto): ChatMessage {
        return chatMessageRepository.save(
            ChatMessage(
                senderName = dto.senderName,
                content = dto.content,
                timestamp = Date.from(dto.timestamp)
            )
        )
    }

    fun getAllMessages(): List<ChatMessageDto> {
        return chatMessageRepository.findAll()
            .map { it.toDto() }
    }

    private fun ChatMessage.toDto() = ChatMessageDto(
        content = this.content,
        senderName = this.senderName,
        timestamp = this.timestamp.toInstant()
    )
}