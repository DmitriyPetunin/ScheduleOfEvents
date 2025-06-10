package ru.kpfu.itis.tomatoevents.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Configuration
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Controller
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl
import ru.kpfu.itis.tomatoevents.service.UserService


abstract class BaseController(
    private val userService: UserService
) {
    protected val currentUser: User
        get() = fetchCurrentUser()

    private fun fetchCurrentUser(): User {
        val authentication = SecurityContextHolder.getContext().authentication
        return when (val principal = authentication.principal) {
            is UserDetailsImpl -> userService.findById(principal.user.id)
            is String -> {
                if (principal.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$"))) {
                    userService.findByEmail(principal) ?: throw IllegalStateException("User not found by email")
                } else {
                    throw IllegalStateException("Principal is string but not a valid email")
                }
            }
            else -> throw IllegalStateException("Unknown principal type: ${principal?.javaClass}")
        }
    }
}