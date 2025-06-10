package ru.kpfu.itis.tomatoevents.service

import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.dto.UserDto
import ru.kpfu.itis.tomatoevents.dto.UserRegistrationDto
import ru.kpfu.itis.tomatoevents.dto.UserUpdateDto
import ru.kpfu.itis.tomatoevents.dto.VipClientRegistrationDto
import ru.kpfu.itis.tomatoevents.entity.Role
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.exception.UserAlreadyExistsException
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import ru.kpfu.itis.tomatoevents.repository.UserRepository


@Service
class UserService (
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
){

    fun findByEmail(email:String) = userRepository.findUserByEmail(email)

    fun findById(id: Long): User {
        return userRepository.findById(id)
            .orElseThrow { UserNotFoundException("User not found with id: $id") }
    }

    fun findAll(): List<User> = userRepository.findAll()

    @Transactional
    fun delete(id: Long) {
        val user = findById(id)
        userRepository.delete(user)
    }

    @Transactional
    fun update(userId: Long, dto: UserUpdateDto):User {
        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException("User not found with id: $userId") }

        dto.firstName?.takeIf { it.isNotBlank() }.let { user.firstName = it }
        dto.lastName?.takeIf { it.isNotBlank() }.let { user.lastName = it }

        return userRepository.save(user)
    }
    @Transactional
    fun save(user:User) = userRepository.save(user)

    @Transactional
    fun register(userDto: UserRegistrationDto):User {
        if (userRepository.findByUserName(userDto.userName) != null) {
            throw UserAlreadyExistsException(message = "Username already taken")
        }
        if (userRepository.findUserByEmail(userDto.email) != null) {
            throw UserAlreadyExistsException(message = "Email already registered")
        }
        val user = userDto.toEntity(passwordEncoder)
        user.role = Role.USER
        return userRepository.save(user)
    }

    @Transactional
    fun registerVipUser(dto: VipClientRegistrationDto, userId: Long): User {

        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException("User not found with ID: $userId") }

        user.apply {
            email = dto.email
            firstName = dto.firstName
            lastName = dto.lastName
            role = Role.VIP // Устанавливаем VIP статус
        }


        return userRepository.save(user)
    }

    @Transactional(readOnly = true)
    fun findAllMinimal(): List<UserDto> {
        return userRepository.findAllMinimalProjection()
    }
}