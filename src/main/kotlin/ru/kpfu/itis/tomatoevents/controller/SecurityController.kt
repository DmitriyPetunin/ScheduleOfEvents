package ru.kpfu.itis.tomatoevents.controller

import jakarta.validation.Valid
import lombok.RequiredArgsConstructor
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.ui.set
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import ru.kpfu.itis.tomatoevents.dto.UserRegistrationDto
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.service.RegistrationService
import ru.kpfu.itis.tomatoevents.util.UserValidator


@Controller
@RequiredArgsConstructor
@RequestMapping("/")
class SecurityController(
    private val validator: UserValidator,
    private val registrationService: RegistrationService
) {

    @GetMapping("login")
    fun loginPage() = "security/login"

    @GetMapping("registration")
    fun registerPage(model: Model): String {
        model["user"] = UserRegistrationDto()
        return "security/register"
    }

    @PostMapping("registration")
    fun performRegistrationPage(
        @ModelAttribute("user")
        @Valid userDto:UserRegistrationDto,
        bindingResult: BindingResult
    ):String{

        validator.validate(userDto,bindingResult)

        if (bindingResult.hasErrors()){
            return "security/register"
        }


        registrationService.register(userDto)

        return "redirect:/login?success";
    }

}