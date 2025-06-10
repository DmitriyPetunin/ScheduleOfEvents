package ru.kpfu.itis.tomatoevents.controller

import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl
import ru.kpfu.itis.tomatoevents.service.UserService
import java.security.Principal


@Controller
class WelcomeController{
    @GetMapping("/")
    fun home(model: Model): String {

        val authentication = SecurityContextHolder.getContext().authentication
        val isAuthenticated = authentication != null && authentication.isAuthenticated && authentication !is AnonymousAuthenticationToken
        println("isAuthenticated = $isAuthenticated")
        model.addAttribute("isAuthenticated", isAuthenticated)
        return "welcome/welcome"
    }

    @PostMapping
    fun redirectForWelcomePage(): String{
        return "redirect:/"
    }
}