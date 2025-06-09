package ru.kpfu.itis.tomatoevents.handler

import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFoundException(ex: UserNotFoundException): String {
        return "redirect:/error?message=${ex.message}"
    }
}