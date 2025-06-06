package ru.kpfu.itis.tomatoevents.controller

import jakarta.mail.Message
import org.springframework.boot.web.servlet.error.ErrorController
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam


@Controller
class CustomErrorController:ErrorController {


    @RequestMapping("/error")
    fun errorPage(
        @RequestParam(required = false)
        message: String?,
        model: Model
    ):String {
        model.addAttribute("errorMessage", message ?: "Произошла неизвестная ошибка")
        return "error/error"
    }
}