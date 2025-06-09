package ru.kpfu.itis.tomatoevents.dto

import jakarta.persistence.*
import ru.kpfu.itis.tomatoevents.entity.Event

data class HallDto (
    val id: Long = 0,
    val name: String,
    val countSeats: Int,
    val events: MutableList<Event> = mutableListOf()
)