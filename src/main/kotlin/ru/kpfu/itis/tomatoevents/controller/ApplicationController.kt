package ru.kpfu.itis.tomatoevents.controller


import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kpfu.itis.tomatoevents.entity.Application
import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.entity.Price
import ru.kpfu.itis.tomatoevents.service.*

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;


@Controller
@PreAuthorize("hasAnyAuthority('VIP', 'ADMIN')")
@RequiredArgsConstructor
class ApplicationController(
    private val applicationService: ApplicationService,
    private val eventsService: EventService,
    private val hallsService: HallService,
    private val userDetailsService: UserDetailsServiceImpl,
    private val priceService: PriceService
) {

    @GetMapping("/create-event")
    fun submitForm(model: Model): String {
        model.addAttribute("event", Event())
        model.addAttribute("halls", hallsService.findAll())
        return "admin/submit"
    }

    @PatchMapping("/submission")
    fun handleEventSubmission(
        @ModelAttribute("event") event: Event,
        @RequestParam("eventDate") @DateTimeFormat(pattern = "yyyy-MM-dd") eventDate: LocalDate,
        @RequestParam("eventTime") @DateTimeFormat(pattern = "HH:mm") eventTime: LocalTime,
        @RequestParam("price1") price1: Int,
        @RequestParam("price2") price2: Int,
        @RequestParam("price3") price3: Int,
        @RequestParam("price4") price4: Int,
        @RequestParam("price5") price5: Int
    ): String {
        event.date = Date.from(
            eventDate.atTime(eventTime)
                .atZone(ZoneId.systemDefault())
                .toInstant()
        )

        event.status = false

        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails
        val user = userDetailsService.findByUsername(userDetails.username)!!

        val application = Application(applicantName = user, event = event).apply {
            isApproved = false
        }

        event.owner = user
        eventsService.save(event)

        listOf(price1, price2, price3, price4, price5).forEach { priceValue ->
            priceService.save(Price(price = priceValue, ownerEvent = event))
        }

        applicationService.save(application)
        return "redirect:/successful-submission"
    }

    @GetMapping("/successful-submission")
    fun successfulSubmission(): String = "admin/successful-submission"

    @GetMapping("/successfully")
    fun creatingEvent(model: Model): String {
        model.addAttribute("event", Event())
        return "admin/create-event"
    }

    @PostMapping("/create-event")
    fun createEvent(event: Event): String = "redirect:/unsuccessfully"
}