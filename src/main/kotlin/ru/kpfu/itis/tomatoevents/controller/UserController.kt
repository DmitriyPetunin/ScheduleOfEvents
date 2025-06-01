package ru.kpfu.itis.tomatoevents.controller

import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.ui.set
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.RequestMapping
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl
import ru.kpfu.itis.tomatoevents.service.UserUpdateService


@Controller
@RequestMapping("/user")
class UserController(
    private val userUpdateService: UserUpdateService,
    private val userDetailsServiceImpl: UserDetailsServiceImpl
) {

    private val currentUser: User
        get() {
            val authentication = SecurityContextHolder.getContext().authentication
            val userDetails = authentication.principal as UserDetails
            return userDetailsServiceImpl.findByUsername(userDetails.username)!!
        }

    @GetMapping
    fun show(model: Model): String {
        model.addAttribute("user", currentUser)
        return "profileView/profileInfo"
    }

    @GetMapping("/edit")
    fun edit(model: Model): String {
        model.addAttribute("user", currentUser)
        return "profileView/edit"
    }

    @GetMapping("/showEvents")
    fun showEvents(model: Model): String {
        model.addAttribute("user", currentUser)
        return "profileView/showEvents"
    }
    @PatchMapping
    fun update(@ModelAttribute("user") person: User): String {
        with(person) {
            userName = userName?.let { it.ifEmpty { null } }
            firstName = firstName?.let { it.ifEmpty { null } }
            surName = surName?.let { it.ifEmpty { null } }
            lastName = lastName?.let { it.ifEmpty { null } }
        }
        userUpdateService.update(currentUser.id, person)
        return "redirect:/user"
    }
}