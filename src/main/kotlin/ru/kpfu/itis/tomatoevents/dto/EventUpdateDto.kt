package ru.kpfu.itis.tomatoevents.dto

import jakarta.validation.constraints.*
import java.time.LocalDate
import java.time.LocalTime


data class EventUpdateDto(
    val id: Long,

    @field:NotBlank(message = "Название не может быть пустым")
    @field:Size(max = 100, message = "Название слишком длинное")
    val name: String,

    @field:NotNull(message = "Выберите зал")
    val hallId: Long,

    @field:NotBlank(message = "Описание не может быть пустым")
    @field:Size(max = 180, message = "Описание слишком длинное")
    val description: String,

    @field:Min(value = 1, message = "Продолжительность должна быть положительной")
    val duration: Long,

    @field:NotNull(message = "Укажите дату")
    @field:FutureOrPresent(message = "Дата должна быть сегодня или в будущем")
    val eventDate: LocalDate,

    @field:NotNull(message = "Укажите время")
    val eventTime: LocalTime
)