package ru.kpfu.itis.tomatoevents.controller

import jakarta.validation.Valid
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Pageable
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import ru.kpfu.itis.tomatoevents.dto.EventUpdateDto
import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.service.ApplicationService
import ru.kpfu.itis.tomatoevents.service.EventService
import ru.kpfu.itis.tomatoevents.service.HallService
import ru.kpfu.itis.tomatoevents.service.VipClientApplicationService
import ru.kpfu.itis.tomatoevents.util.atTimeToDate
import ru.kpfu.itis.tomatoevents.util.convertListToPage
import ru.kpfu.itis.tomatoevents.exception.HallNotFoundException
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import ru.kpfu.itis.tomatoevents.util.format
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.*


@Controller
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/admin/events")
class AdminController(
    private val applicationService: ApplicationService,
    private val vipClientApplicationService: VipClientApplicationService,
    private val eventsService: EventService,
    private val hallService: HallService
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping
    fun events(
        @RequestParam(required = false)
        choice: String?,
        pageable: Pageable,
        model:Model
    ): String {
        val events = when (choice) {
            "past" -> { eventsService.findEventByDateBefore() }
            else ->  eventsService.findEventByDateAfter()
        }
        val page = convertListToPage(events, pageable)
        model.addAttribute("eventsPage", page)
        return "admin/events/events"
    }

    @GetMapping("/application")
    fun successPage(model: Model): String {
        model.addAttribute("applications", applicationService.findAll())
        return "admin/application"
    }

    @GetMapping("/vip-application")
    fun showVipApplication(model: Model): String {
        model.addAttribute("applications", vipClientApplicationService.findAll())
        return "admin/vip-application"
    }

    @PostMapping("/approve/{id}")
    fun approve(@PathVariable id: Long, model: Model): String {
        applicationService.approveApplication(id)
        model.addAttribute("message", "Application with ID $id approved successfully!")
        return "redirect:/admin/events/application"
    }

    @PostMapping("/reject/{id}")
    fun reject(@PathVariable id: Long, model: Model): String {
        applicationService.rejectApplication(id)
        model.addAttribute("message", "Application with ID $id rejected successfully!")
        return "redirect:/admin/events/application"
    }

    @GetMapping("/requests")
    fun requests(): String = "admin/events/requests"

    @GetMapping("/{id}/edit")
    fun edit(@PathVariable id: Long, model: Model): String {
        val event = eventsService.findById(id)
        model.addAttribute("event", event)
        model.addAttribute("halls", hallService.findAll())
        return "admin/events/edit"
    }

    @GetMapping("/{id}")
    fun show(@PathVariable id: Long, model: Model): String {
        model.addAttribute("event", eventsService.findById(id))
        model.addAttribute("formatDate", {date:Date ->
            date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format()
        })
        return "admin/events/show"
    }

    @PatchMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @ModelAttribute("event") eventUpdateDto: EventUpdateDto,
        bindingResult: BindingResult,
        model: Model,
        redirectAttributes: RedirectAttributes
    ): String {
        if (bindingResult.hasErrors()) {
            model.addAttribute("halls", hallService.findAll())
            return "admin/events/edit"
        }

        return try {
            val existingEvent = eventsService.findById(id)
            val hall = hallService.findById(eventUpdateDto.hallId)

            val updatedEvent = existingEvent.copy(
                name = eventUpdateDto.name,
                hall = hall,
                description = eventUpdateDto.description,
                duration = eventUpdateDto.duration,
                date = eventUpdateDto.eventDate.atTimeToDate(eventUpdateDto.eventTime),
                owner = existingEvent.owner
            )

            val event = eventsService.updateEvent(updatedEvent)

            // Определяем редирект в зависимости от даты события
            val redirectChoice = if (event.date.after(Date())) "current" else "past"
            "redirect:/admin/events?choice=$redirectChoice"

        } catch (e: UserNotFoundException) {
            redirectAttributes.addFlashAttribute("error", "Owner not found: ${e.message}")
            "redirect:/admin/events"
        } catch (e: HallNotFoundException) {
            redirectAttributes.addFlashAttribute("error", "Hall not found: ${e.message}")
            "redirect:/admin/events/edit/$id"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", "Update failed: ${e.message}")
            "redirect:/admin/events/edit/$id"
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
    fun approveVip(@PathVariable id: Long, model: Model): String {
        vipClientApplicationService.approveApplication(id)
        return "redirect:/admin/events/vip-application"
    }

    @PostMapping("/reject-vip/{id}")
    fun rejectVip(@PathVariable id: Long, model: Model): String {
        vipClientApplicationService.rejectApplication(id)
        return "redirect:/admin/events/vip-application"
    }
}