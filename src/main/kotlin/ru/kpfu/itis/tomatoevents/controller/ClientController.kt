package ru.kpfu.itis.tomatoevents.controller

import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import ru.kpfu.itis.tomatoevents.dto.VipClientRegistrationDto
import ru.kpfu.itis.tomatoevents.entity.VipApplication
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl
import ru.kpfu.itis.tomatoevents.service.VipClientApplicationService
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl
import ru.kpfu.itis.tomatoevents.service.UserService

@Controller
@RequestMapping("/vip-client/")
class ClientController(
    private val vipClientApplicationService: VipClientApplicationService,
    private val userService: UserService
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping("/register")
    fun submitForm(model: Model, redirectAttributes: RedirectAttributes): String {
        return try {
            val authentication = SecurityContextHolder.getContext().authentication
            val userDetails = authentication.principal as UserDetailsImpl
            val user = userService.findById(userDetails.user.id)

            model.addAttribute("user", user)
            model.addAttribute("registrationDto", VipClientRegistrationDto(
                email = user.email ?: "",
                firstName = user.firstName ?: "",
                lastName = user.lastName ?: "",
            ))

            if (vipClientApplicationService.findByOwnerId(user.id) != null) {
                "client/success"
            } else {
                "client/register"
            }
        } catch (e: UserNotFoundException) {
            redirectAttributes.addFlashAttribute("error", "Пользователь не найден")
            "client/register"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка: ${e.message}")
            "client/register"
        }
    }

    @PostMapping("/send")
    fun register(
        @ModelAttribute("registrationDto") @Valid registrationDto: VipClientRegistrationDto,
        bindingResult: BindingResult,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            logger.info("Starting VIP client registration process for email: ${registrationDto.email}")

            val authentication = SecurityContextHolder.getContext().authentication
            val userDetails = authentication.principal as UserDetailsImpl

            logger.debug("Authenticated user: ${userDetails.username}")

            val registeredUser = userService.registerVipUser(registrationDto, userDetails.user.id)

            vipClientApplicationService.save(VipApplication(applicant = registeredUser))

            logger.info("Successfully registered VIP client with ID: ${registeredUser.id}")

            "client/success"
        } catch (e: Exception) {
            logger.error("VIP client registration failed for email: ${registrationDto.email}", e)
            redirectAttributes.addFlashAttribute("error", "Registration failed: ${e.message}")
            "redirect:/vip-client/register"
        }
    }
}