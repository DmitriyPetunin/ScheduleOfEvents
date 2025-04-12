package ru.kpfu.itis.tomatoevents.service

import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.repository.UserRepository
import java.util.*

class UserService(
    private val userRepository: UserRepository
) {

    fun findUserById(id:Long): User {
        return userRepository.findById(id)
            .orElseThrow{IllegalArgumentException("User with id $id not found")}
    }
}