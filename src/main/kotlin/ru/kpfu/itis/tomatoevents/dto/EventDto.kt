package ru.kpfu.itis.tomatoevents.dto

import ru.kpfu.itis.tomatoevents.entity.Hall
import ru.kpfu.itis.tomatoevents.entity.User
import java.time.LocalDate
import java.time.LocalTime

data class EventDto(
    val id:Long = 0,
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val age: String = "",
    val owner: User = User.EMPTY,
    val status:Boolean = false,
    val eventDate: LocalDate = LocalDate.now(),
    val eventTime: LocalTime = LocalTime.now().plusHours(1),
    val duration: Long = 0,
    val hall: Hall = Hall.EMPTY,
    val prices: List<Int> = emptyList()
)