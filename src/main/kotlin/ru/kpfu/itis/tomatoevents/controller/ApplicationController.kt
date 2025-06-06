package ru.kpfu.itis.tomatoevents.controller


import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import ru.kpfu.itis.tomatoevents.dto.EventDto
import ru.kpfu.itis.tomatoevents.entity.Application
import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.entity.Price
import ru.kpfu.itis.tomatoevents.service.*
import ru.kpfu.itis.tomatoevents.exception.HallNotFoundException
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;


@Controller
@PreAuthorize("hasAnyAuthority('VIP', 'ADMIN')")
class ApplicationController(
    private val applicationService: ApplicationService,
    private val eventsService: EventService,
    private val hallsService: HallService,
    private val userDetailsService: UserDetailsServiceImpl,
    private val priceService: PriceService
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping("/create-event")
    fun submitForm(model: Model): String {
        model.addAttribute("event", EventDto())
        model.addAttribute("halls", hallsService.findAll())
        return "admin/submit"
    }

    @PatchMapping("/submission")
    fun handleEventSubmission(
        @ModelAttribute("event") @Valid eventDto: EventDto,
        bindingResult: BindingResult,
        redirectAttributes: RedirectAttributes,
        model: Model
    ): String {

        if (bindingResult.hasErrors()) {
            model.addAttribute("halls", hallsService.findAll())
            return "admin/submit"
        }
        return try {
            val authentication = SecurityContextHolder.getContext().authentication

            val user = userDetailsService.findByUsername(authentication.name)
            val hall = hallsService.findById(eventDto.hallId)

            val event = Event(
                name = eventDto.name,
                description = eventDto.description,
                category = eventDto.category,
                age = eventDto.age,
                date = convertToDate(eventDto.eventDate, eventDto.eventTime),
                duration = eventDto.duration,
                owner = user,
                hall = hall,
            )

            val savedEvent = eventsService.save(event)

            eventDto.prices.forEach { priceValue ->
                priceService.save(Price(price = priceValue, ownerEvent = savedEvent))
            }

            applicationService.save(
                Application(
                    applicant = user,
                    event = savedEvent,
                )
            )
            "redirect:/successful-submission"
        }catch (e: UserNotFoundException) {
            redirectAttributes.addFlashAttribute("error", "User not found: ${e.message}")
            "redirect:/admin/submit"
        } catch (e: HallNotFoundException){
            redirectAttributes.addFlashAttribute("error", "Hall not found: ${e.message}")
            "redirect:/admin/submit"
        } catch (e:Exception){
            redirectAttributes.addFlashAttribute("error", "Submission failed")
            "redirect:/admin/submit"
        }
    }

    @GetMapping("/successful-submission")
    fun successfulSubmission(): String = "admin/successful-submission"

    @GetMapping("/successfully")
    fun creatingEvent(model: Model): String {
        model.addAttribute("event",EventDto())
        return "admin/create-event"
    }

    @PostMapping("/create-event")
    fun createEvent(event: Event): String = "redirect:/unsuccessfully"

    private fun convertToDate(date: LocalDate, time: LocalTime): Date {
        return Date.from(
            date.atTime(time)
                .atZone(ZoneId.systemDefault())
                .toInstant()
        )
    }
}