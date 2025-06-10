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
import ru.kpfu.itis.tomatoevents.dto.EventCreateDto
import ru.kpfu.itis.tomatoevents.dto.EventDto
import ru.kpfu.itis.tomatoevents.entity.Application
import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.entity.Price
import ru.kpfu.itis.tomatoevents.service.*
import ru.kpfu.itis.tomatoevents.exception.HallNotFoundException
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl
import ru.kpfu.itis.tomatoevents.util.toDto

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
    private val priceService: PriceService,
    private val userService: UserService
):BaseController(userService = userService) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping("/create-event")
    fun submitForm(model: Model): String {
        model.addAttribute("event", EventCreateDto())
        model.addAttribute("halls", hallsService.findAll().map { it.toDto() })
        return "admin/submit"
    }

    @PatchMapping("/submission")
    fun handleEventSubmission(
        @ModelAttribute("event") @Valid eventDto: EventCreateDto,
        bindingResult: BindingResult,
        redirectAttributes: RedirectAttributes,
        model: Model
    ): String {

        val listOfPrice = listOf(500,1000,1500,2000,2500)

        if (bindingResult.hasErrors()) {
            bindingResult.allErrors.forEach { error ->
                logger.error("Validation error: ${error.objectName} - ${error.defaultMessage}")
            }
            model.addAttribute("halls", hallsService.findAll().map { it.toDto() })
            return "admin/submit"
        }
        return try {
            val hall = hallsService.findById(eventDto.hallId)

            val event = Event(
                name = eventDto.name,
                description = eventDto.description,
                category = eventDto.category,
                age = eventDto.age,
                date = convertToDate(eventDto.eventDate, eventDto.eventTime),
                duration = eventDto.duration,
                owner = currentUser,
                hall = hall,
            )

            val savedEvent = eventsService.save(event)

            listOfPrice.forEach { priceValue ->
                priceService.save(Price(price = priceValue, ownerEvent = savedEvent))
            }

            eventsService.updateEventPrices(eventId = savedEvent.id, newPrices = listOfPrice)

            applicationService.save(
                Application(
                    applicant = currentUser,
                    event = savedEvent,
                )
            )
            "redirect:/successful-submission"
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
        model.addAttribute("event",EventCreateDto())
        return "admin/submit"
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