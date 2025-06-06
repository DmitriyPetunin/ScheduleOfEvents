package ru.kpfu.itis.tomatoevents.service

import jakarta.validation.constraints.NotNull
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.dto.UserUpdateDto
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import ru.kpfu.itis.tomatoevents.repository.UserRepository


@Service
class UserUpdateService(
    private val userRepository: UserRepository,
) {

    @Transactional
    fun update(userId: Long, dto: UserUpdateDto) {
        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException("User not found with id: $userId") }

        dto.firstName?.takeIf { it.isNotBlank() }?.let { user.firstName = it }
        dto.lastName?.takeIf { it.isNotBlank() }?.let { user.lastName = it }


        userRepository.save(user)
    }
}