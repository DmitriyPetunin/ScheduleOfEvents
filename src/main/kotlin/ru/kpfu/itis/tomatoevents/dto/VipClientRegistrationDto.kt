package ru.kpfu.itis.tomatoevents.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class VipClientRegistrationDto(
    @field:Email
    @field:NotBlank
    val email: String,

    @field:NotBlank
    @field:Size(min = 2, max = 50)
    val firstName: String,

    @field:NotBlank
    @field:Size(min = 2, max = 50)
    val lastName: String,
)