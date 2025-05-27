package ru.kpfu.itis.tomatoevents.controller

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping


@Controller
class WelcomeController {


    @GetMapping
    fun showPage(): String{
        return "welcome/welcome"
    }

    @PostMapping
    fun redirectForWelcomePage(): String{
        return "redirect:/"
    }
}