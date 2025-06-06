package ru.kpfu.itis.tomatoevents.dto

import java.time.Instant


data class ChatMessage(
    val content: String,
    val sender: String,
    val timestamp: Instant = Instant.now()
)