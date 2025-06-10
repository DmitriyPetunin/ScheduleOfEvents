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

    @GetMapping("{type}/{eventId}")
    fun showPage(
        @PathVariable("type") type: String,
        @PathVariable("eventId") eventId: Long,
        model: Model,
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
        println("jsonReservedSeats = $jsonReservedSeats")
        println("jsonPriceSeats = $jsonPriceSeats")
        println("jsonPriceId = $jsonPriceId")

        with(model) {
            addAttribute("seatData", "")
            addAttribute("event", event)
            addAttribute("reservedSeats", jsonReservedSeats)
            addAttribute("priceSeats", jsonPriceSeats)
            addAttribute("priceId", jsonPriceId)
            addAttribute("time", formattedDateTime)
            addAttribute("priceSeatsForHtml", event.prices.map { it.price }.sorted())
            addAttribute("typeHall", type.toInt())
        }

        return "order/show"
    }

    @PostMapping("/more/{typeHall}/{eventId}")
    fun checkSeats(
        @ModelAttribute("seatData") seatData: String,
        @PathVariable("eventId") eventId: Int,
        @PathVariable("typeHall") typeHall: Int
    ): String {
        if (seatData.isBlank()) {
            return "redirect:/order?type=${typeHall}&e=$eventId&error=no_seats_selected"
        }
        println("seatData = $seatData")

        return "redirect:/payment?e=$eventId&seats=${seatData}"
    }
}