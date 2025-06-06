package ru.kpfu.itis.tomatoevents.controller

import jakarta.validation.Valid
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.ui.set
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import ru.kpfu.itis.tomatoevents.dto.UserUpdateDto
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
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
            return userDetailsServiceImpl.findByUsername(userDetails.username)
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
    fun update(
        @ModelAttribute("user") @Valid userUpdateDto: UserUpdateDto,
        bindingResult: BindingResult,
        model: Model,
        redirectAttributes: RedirectAttributes
    ): String {
        if (bindingResult.hasErrors()) {
            model.addAttribute("org.springframework.validation.BindingResult.user", bindingResult)
            return "profileView/edit"
        }
        try {
            userUpdateService.update(currentUser.id, userUpdateDto)
            redirectAttributes.addFlashAttribute("successMessage", "Данные успешно обновлены")
        } catch (e: UserNotFoundException) {
            redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден")
            return "redirect:/login"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении данных")
            return "redirect:/error"
        }

        return "redirect:/user"
    }
}