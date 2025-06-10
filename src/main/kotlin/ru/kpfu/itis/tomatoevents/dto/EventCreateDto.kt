package ru.kpfu.itis.tomatoevents.dto

import jakarta.validation.constraints.*
import ru.kpfu.itis.tomatoevents.entity.Hall
import ru.kpfu.itis.tomatoevents.util.toDto
import java.time.LocalDate
import java.time.LocalTime

class EventCreateDto (
    @field:NotBlank(message = "Название обязательно")
    val name: String = "",

    @field:NotBlank(message = "Описание обязательно")
    val description: String = "",

    @field:NotNull(message = "Категория обязательна")
    val category: String = "",

    @field:NotNull(message = "Укажите возрастное ограничение")
    val age: String = "",

    @field:NotNull(message = "Укажите дату")
    val eventDate: LocalDate = LocalDate.now(),

    @field:NotNull(message = "Укажите время")
    val eventTime: LocalTime = LocalTime.now().plusHours(1),

    @field:Min(value = 1, message = "Продолжительность должна быть больше 0")
    val duration: Long = 0,
    @field:NotNull(message = "Выберите зал")
    val hallId: Long = 0
)