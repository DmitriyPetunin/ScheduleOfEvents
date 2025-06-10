package ru.kpfu.itis.tomatoevents.controller

import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import ru.kpfu.itis.tomatoevents.dto.UserUpdateDto
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl
import ru.kpfu.itis.tomatoevents.service.TicketService
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl
import ru.kpfu.itis.tomatoevents.service.UserService
import ru.kpfu.itis.tomatoevents.util.toTicketDto


@Controller
@RequestMapping("/user")
class UserController(
    private val userService: UserService,
): BaseController(userService = userService) {
    private val logger = LoggerFactory.getLogger(this::class.java)


    @GetMapping
    fun showProfile(model: Model): String {
        logger.info("Отображение профиля пользователя ${currentUser.userName}")
        val user = userService.findById(currentUser.id)
        val tickets = user.tickets.map { it.toTicketDto() }
        model.addAttribute("user", user)
        model.addAttribute("tickets", tickets)
        return "profileView/profileInfo"
    }

    @GetMapping("/edit")
    fun showEditForm(model: Model): String {
        model.addAttribute("user", userService.findById(currentUser.id))
        return "profileView/edit"
    }

    @GetMapping("/showEvents")
    fun showUserEvents(model: Model): String {
        val user = userService.findById(currentUser.id)
        val tickets = user.tickets
        model.addAttribute("user", user)
        model.addAttribute("tickets", tickets.map { it.toTicketDto() })
        return "profileView/showEvents"
    }

    @PatchMapping
    fun updateProfile(
        @ModelAttribute("user") @Valid userUpdateDto: UserUpdateDto,
        bindingResult: BindingResult,
        redirectAttributes: RedirectAttributes
    ): String {
        if (bindingResult.hasErrors()) {
            logger.warn("Ошибки валидации: ${bindingResult.allErrors}")
            return "profileView/edit"
        }

        userService.update(currentUser.id, userUpdateDto)
        logger.info("Профиль обновлен: ${currentUser.userName}")
        redirectAttributes.addFlashAttribute("success", "Данные обновлены")
        return "redirect:/user"
    }
}