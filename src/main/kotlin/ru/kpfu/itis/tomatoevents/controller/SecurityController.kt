package ru.kpfu.itis.tomatoevents.controller

import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*
import ru.kpfu.itis.tomatoevents.dto.UserRegistrationDto
import ru.kpfu.itis.tomatoevents.service.RegistrationService
import ru.kpfu.itis.tomatoevents.exception.UserAlreadyExistsException
import ru.kpfu.itis.tomatoevents.util.UserValidator


@Controller
@RequestMapping("/")
class SecurityController(
    private val validator: UserValidator,
    private val registrationService: RegistrationService
) {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping("login")
    fun loginPage(
        @RequestParam(required = false) error: String?,
        @RequestParam(required = false) logout: String?,
        model: Model
    ): String {
        if (error != null) {
            model.addAttribute("error", "Неверное имя пользователя или пароль")
        }
        if (logout != null) {
            model.addAttribute("message", "Вы успешно вышли из системы")
        }
        return "security/login"
    }

    @GetMapping("registration")
    fun registerPage(model: Model): String {
        model.addAttribute("user",UserRegistrationDto())
        return "security/registration"
    }

    @PostMapping("registration")
    fun performRegistrationPage(
        @ModelAttribute("user")
        @Valid userDto:UserRegistrationDto,
        bindingResult: BindingResult,
        model: Model
    ):String{

        validator.validate(userDto,bindingResult)

        if (bindingResult.hasErrors()){
            logger.warn("Registration validation errors: ${bindingResult.allErrors}")
            return "security/registration"
        }

        return try {
            registrationService.register(userDto)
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