package ru.kpfu.itis.tomatoevents.service

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.dto.UserRegistrationDto
import ru.kpfu.itis.tomatoevents.entity.Role
import ru.kpfu.itis.tomatoevents.repository.UserRepository
import ru.kpfu.itis.tomatoevents.exception.UserAlreadyExistsException


@Service
class RegistrationService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {


    @Transactional
    fun register(userDto: UserRegistrationDto) {
        if (userRepository.findByUserName(userDto.userName) != null) {
            throw UserAlreadyExistsException(message = "Username already taken")
        }
        if (userRepository.findUserByEmail(userDto.email) != null) {
            throw UserAlreadyExistsException(message = "Email already registered")
        }
        val user = userDto.toEntity(passwordEncoder)
        user.role = Role.USER
        userRepository.save(user)
    }

}