package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import ru.kpfu.itis.tomatoevents.util.DatabaseTables
import java.util.*

@Entity
@Table(name = DatabaseTables.CHAT_MESSAGES)
data class ChatMessage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val senderName: String,

    @Column(nullable = false)
    val content: String,

    @Column(nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    val timestamp: Date
)