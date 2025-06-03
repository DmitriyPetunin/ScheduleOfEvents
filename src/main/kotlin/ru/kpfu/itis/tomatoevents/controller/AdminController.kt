package ru.kpfu.itis.tomatoevents.controller

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.service.ApplicationService
import ru.kpfu.itis.tomatoevents.service.EventService
import ru.kpfu.itis.tomatoevents.service.HallService
import ru.kpfu.itis.tomatoevents.service.VipClientApplicationService
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.*


@Controller
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/admin/events")
class AdminController(
    private val applicationService: ApplicationService,
    private val vipClientApplicationService: VipClientApplicationService,
    private val eventsService: EventService,
    private val hallsService: HallService
) {

    @GetMapping
    fun events(model: Model, @RequestParam(required = false) choice: String?): String {
        when (choice) {
            "past" -> {
                println(eventsService.findEventByDateBefore().size)
                model.addAttribute("events", eventsService.findEventByDateBefore())
            }
            "current" -> model.addAttribute("events", eventsService.findEventByDateAfter())
            else -> model.addAttribute("events", eventsService.findEventByDateAfter())
        }
        return "admin/events/events"
    }

    @GetMapping("/application")
    fun successPage(model: Model): String {
        model.addAttribute("applications", applicationService.findAll())
        return "admin/application"
    }

    @GetMapping("/vip-application")
    fun showVipApplication(model: Model): String {
        println("ds")
        model.addAttribute("applications", vipClientApplicationService.findAll())
        return "admin/vip-application"
    }

    @PostMapping("/approve/{id}")
    fun approve(@PathVariable id: Int, model: Model): String {
        applicationService.approveApplication(id)
        model.addAttribute("message", "Application with ID $id approved successfully!")
        return "redirect:/admin/events/application"
    }

    @PostMapping("/reject/{id}")
    fun reject(@PathVariable id: Int, model: Model): String {
        applicationService.rejectApplication(id)
        model.addAttribute("message", "Application with ID $id rejected successfully!")
        return "redirect:/admin/events/application"
    }

    @GetMapping("/requests")
    fun requests(): String = "admin/events/requests"

    @GetMapping("/{id}/edit")
    fun edit(@PathVariable id: Long, model: Model): String {
        val event = eventsService.findOne(id)
        println(event.hall.name)
        model.addAttribute("event", event)
        model.addAttribute("halls", hallsService.findAll())
        return "admin/events/edit"
    }

    @GetMapping("/{id}")
    fun show(@PathVariable id: Long, model: Model): String {
        model.addAttribute("event", eventsService.findOne(id))
        return "admin/events/show"
    }

    @PatchMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @ModelAttribute("event") updatedEvent: Event,
        @RequestParam("eventDate") @DateTimeFormat(pattern = "yyyy-MM-dd") eventDate: LocalDate,
        @RequestParam("eventTime") @DateTimeFormat(pattern = "HH:mm") eventTime: LocalTime
    ): String {
        updatedEvent.date = Date.from(
            eventDate.atTime(eventTime)
                .atZone(ZoneId.systemDefault())
                .toInstant()
        )
        updatedEvent.owner = eventsService.findOne(id).owner
        eventsService.updateEvent(id, updatedEvent)
        return if (updatedEvent.date.after(Date())) {
            "redirect:/admin/events?choice=current"
        } else {
            "redirect:/admin/events?choice=past"
        }
    }

    @PostMapping("/{id}")
    fun editEvent(@PathVariable id: String): String = "redirect:/admin/events/$id/edit"

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): String {
        eventsService.deleteEvent(id)
        return "redirect:/admin/events"
    }

    @PostMapping("/approve-vip/{id}")
    fun approveVip(@PathVariable id: Int, model: Model): String {
        vipClientApplicationService.approveApplication(id)
        return "redirect:/admin/events/vip-application"
    }

    @PostMapping("/reject-vip/{id}")
    fun rejectVip(@PathVariable id: Int, model: Model): String {
        vipClientApplicationService.rejectApplication(id)
        return "redirect:/admin/events/vip-application"
    }
}