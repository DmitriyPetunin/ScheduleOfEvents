package ru.kpfu.itis.tomatoevents.dto

import java.time.LocalDate
import java.time.LocalTime

data class EventDto(
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val age: String = "",
    val eventDate: LocalDate = LocalDate.now(),
    val eventTime: LocalTime = LocalTime.now().plusHours(1),
    val duration: Long = 0,
    val hallId: Long = 0,
    val prices: List<Int> = emptyList()
)