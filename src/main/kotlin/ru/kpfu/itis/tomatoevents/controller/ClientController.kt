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
): BaseController(userService = userService) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping("/register")
    fun submitForm(model: Model, redirectAttributes: RedirectAttributes): String {
        return try {

            model.addAttribute("user", currentUser)
            model.addAttribute("registrationDto", VipClientRegistrationDto(
                email = currentUser.email ?: "",
                firstName = currentUser.firstName ?: "",
                lastName = currentUser.lastName ?: "",
            ))

            if (vipClientApplicationService.findByOwnerId(currentUser.id) != null) {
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



            logger.debug("Authenticated user: ${currentUser.userName}")

            val registeredUser = userService.registerVipUser(registrationDto, currentUser.id)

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