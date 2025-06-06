package ru.kpfu.itis.tomatoevents.controller

import jakarta.validation.Valid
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

@Controller
@RequestMapping("/vip-client/")
class ClientController(
    private val vipClientApplicationService: VipClientApplicationService,
    private val userDetailsService: UserDetailsServiceImpl
) {

    @GetMapping("/register")
    fun submitForm(model: Model, redirectAttributes: RedirectAttributes): String {
        return try {
            val authentication = SecurityContextHolder.getContext().authentication
            val userDetails = authentication.principal as UserDetails
            val user = userDetailsService.findByUsername(userDetails.username)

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
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails
        return try {
            val currentUser = userDetailsService.findByUsername(userDetails.username)
                .apply {
                    email = registrationDto.email
                    firstName = registrationDto.firstName
                    lastName = registrationDto.lastName
                }

            userDetailsService.save(currentUser)
            vipClientApplicationService.save(VipApplication(applicantName = currentUser))
            "client/success"
        }catch (e: UserNotFoundException) {
            redirectAttributes.addFlashAttribute("error", "Account not found")
            "redirect:/login"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", "Registration failed")
            "redirect:/vip-client/register"
        }
    }
}