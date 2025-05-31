package ru.kpfu.itis.tomatoevents.controller

import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.ui.set
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl


@Controller
@RequestMapping("/user")
class UserController(
    private val userDetailsServiceImpl: UserDetailsServiceImpl
) {

    @GetMapping()
    fun getProfilePage(model: Model): String {
        val authentication: Authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails
        val name = userDetails.username
        val user = userDetailsServiceImpl.findByUserName(name)
        model["user"] = user
        return "profileView/profileInfo"
    }
}