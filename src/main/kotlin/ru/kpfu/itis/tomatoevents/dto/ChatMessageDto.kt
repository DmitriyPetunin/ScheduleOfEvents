package ru.kpfu.itis.tomatoevents.dto

import java.time.Instant

data class ChatMessageDto(
    val content: String,
    val senderName: String,
    val timestamp: Instant = Instant.now()
)