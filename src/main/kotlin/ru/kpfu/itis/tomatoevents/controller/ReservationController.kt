package ru.kpfu.itis.tomatoevents.controller


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kpfu.itis.tomatoevents.service.EventService

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/order")
class ReservationController(
    private val eventsService: EventService
) {
    private val mapper = ObjectMapper()

    @GetMapping
    fun showPage(
        model: Model,
        @RequestParam("type") type: Int,
        @RequestParam("e") eventId: Long
    ): String {
        val event = eventsService.findById(eventId)

        val dateTime = LocalDateTime.ofInstant(event.date.toInstant(), ZoneId.of("Europe/Moscow"))
        val formattedDateTime = dateTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))

        val reserved = event.tickets
            .map { "${it.col} ${it.row}" }
            .toHashSet()

        val (jsonReservedSeats, jsonPriceSeats, jsonPriceId) = try {
            Triple(
                mapper.writeValueAsString(reserved),
                mapper.writeValueAsString(event.prices.map { it.price }.sorted()),
                mapper.writeValueAsString(event.prices.sortedBy { it.price }.map { it.id })
            )
        } catch (e: JsonProcessingException) {
            e.printStackTrace()
            Triple("", "", "")
        }

        with(model) {
            addAttribute("seatData", "")
            addAttribute("event", event)
            addAttribute("reservedSeats", jsonReservedSeats)
            addAttribute("priceSeats", jsonPriceSeats)
            addAttribute("priceId", jsonPriceId)
            addAttribute("time", formattedDateTime)
            addAttribute("priceSeatsForHtml", event.prices.map { it.price }.sorted())
            addAttribute("typeHall", type)
        }

        return "order/show"
    }

    @PostMapping("/more/{event}")
    fun checkSeats(
        @ModelAttribute("seatData") seatData: String,
        @PathVariable("event") eventId: Int,
        @PathVariable("event") type: Int
    ): String {
        if (seatData.isBlank()) {
            return "redirect:/order?type=${type}&e=$eventId&error=no_seats_selected"
        }

        return "redirect:/payment?e=$eventId&seats=${seatData}"
    }
}