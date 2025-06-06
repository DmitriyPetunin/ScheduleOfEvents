package ru.kpfu.itis.tomatoevents.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size
import org.springframework.security.crypto.password.PasswordEncoder
import ru.kpfu.itis.tomatoevents.entity.User

data class UserRegistrationDto(
    @field:NotEmpty(message = "Имя пользователя обязательно")
    @field:Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
    val userName:String = "",

    @field:Email(message = "Некорректный формат email")
    @field:NotEmpty(message = "Email обязателен")
    val email:String = "",

    @field:NotEmpty(message = "Пароль обязателен")
    @field:Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
    val password:String = ""
){
    fun toEntity(passwordEncoder: PasswordEncoder): User = User(
        userName = userName,
        email = email,
        password = passwordEncoder.encode(password),
        firstName = null,
        lastName = null
    )
}