package ru.kpfu.itis.tomatoevents.controller

import jakarta.servlet.http.HttpSession
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*
import ru.kpfu.itis.tomatoevents.dto.UserRegistrationDto
import ru.kpfu.itis.tomatoevents.exception.UserAlreadyExistsException
import ru.kpfu.itis.tomatoevents.service.UserService
import ru.kpfu.itis.tomatoevents.util.UserValidator


@Controller
@RequestMapping("/")
class SecurityController(
    private val validator: UserValidator,
    private val userService: UserService
) {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping("login")
    fun loginPage(
        @RequestParam(required = false) error: String?,
        @RequestParam(required = false) logout: String?,
        model: Model,
        session: HttpSession
    ): String {
        if (error != null) {
            model.addAttribute("error", "Неверное имя пользователя или пароль")

            val attempts = (session.getAttribute("loginAttempts") as? Int ?: 0) + 1
            session.setAttribute("loginAttempts", attempts)

            if (attempts > 3) {
                model.addAttribute("showCaptcha", true)
            }
        }
        if (logout != null) {
            model.addAttribute("message", "Вы успешно вышли из системы")
            session.invalidate()
        }
        return "security/login"
    }

    @GetMapping("registration")
    fun registerPage(model: Model,session: HttpSession): String {
        if (session.getAttribute("user") != null) {
            return "redirect:/"
        }
        model.addAttribute("user",UserRegistrationDto())
        return "security/registration"
    }

    @PostMapping("registration")
    fun performRegistrationPage(
        @ModelAttribute("user")
        @Valid userDto:UserRegistrationDto,
        bindingResult: BindingResult,
        model: Model,
        session: HttpSession
    ):String{

        validator.validate(userDto,bindingResult)

        if (bindingResult.hasErrors()){
            logger.warn("Registration validation errors: ${bindingResult.allErrors}")
            return "security/registration"
        }

        return try {
            val user = userService.register(userDto)
            session.setAttribute("user", user)
            session.setAttribute("userId", user.id)
            session.setAttribute("username", user.userName)
            session.maxInactiveInterval = 30 * 60
            "redirect:/login?success"
        }catch (e: RuntimeException){
            when(e){
                is UserAlreadyExistsException -> {
                    logger.error("Registration failed for user ${userDto.userName}", e.message)
                    bindingResult.rejectValue("username","user.exists", e.message?:"")
                }
                else -> {
                    logger.error("Unexpected error during registration for user ${userDto.userName}",e)
                    bindingResult.reject("registration.error", "Неизвестная ошибка. Попробуйте позже.")
                }
            }
            "security/registration"
        }
    }

}