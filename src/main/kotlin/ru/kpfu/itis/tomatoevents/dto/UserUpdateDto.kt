package ru.kpfu.itis.tomatoevents.dto

import jakarta.validation.constraints.Size

data class UserUpdateDto(

    @field:Size(max = 50, message = "Имя должно быть не длиннее 50 символов")
    val firstName: String? = null,

    @field:Size(max = 50, message = "Фамилия должна быть не длиннее 50 символов")
    val lastName: String? = null,
)