package ru.kpfu.itis.tomatoevents.controller

import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import ru.kpfu.itis.tomatoevents.service.EventService
import ru.kpfu.itis.tomatoevents.util.InputTextExtractor
import ru.kpfu.itis.tomatoevents.util.convertListToPage
import ru.kpfu.itis.tomatoevents.util.toDto
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Controller
@RequestMapping("/events")
class EventController(
    private val eventService: EventService
) {
    @GetMapping
    fun showEvents(
        @RequestParam(value = "firstParam", required = false, defaultValue = "defaultFirst") firstParam: String,
        @RequestParam(value = "secondParam", required = false, defaultValue = "defaultSecond") secondParam: String,
        @RequestParam(value = "page", required = false, defaultValue = "0") page: Int,
        @RequestParam(value = "limit", required = false, defaultValue = "2") limit: Int,
        model: Model
    ): String {
        val pageable = PageRequest.of(page, limit)

        var eventList = eventService.findAll()
            .filter { it.status }
            .sortedBy { it.date }

        if (secondParam != "defaultSecond") {
            eventList = eventService.findAllByCategoryOrName(secondParam)
        }

        if (firstParam != "defaultFirst") {
            eventList = when (firstParam) {
                "age" -> eventList.sortedByDescending { it.age } // Сортировка по убыванию возраста
                "date" -> eventList.sortedBy { it.date }
                "ageReverse" -> eventList.sortedBy { it.age } // Сортировка по возрастанию возраста
                else -> eventList.sortedByDescending { it.date }
            }
        }

        val eventPage = convertListToPage(eventList, pageable)

        model.addAttribute("event", eventPage.map { it.toDto() })
        model.addAttribute("numbers", (0 until eventPage.totalPages).toList())

        model.addAttribute("firstParam", firstParam)
        model.addAttribute("secondParam", secondParam)
        model.addAttribute("page", page)
        model.addAttribute("search", InputTextExtractor())

        return "scheduleEvents/Events"
    }

    @PostMapping("/{firstParam}/{secondParam}/{page}")
    fun filterEvent(
        @PathVariable("firstParam") firstParam: String,
        @PathVariable("secondParam") thirdParam: String,
        @PathVariable("page") page: Int
    ): String {
        return "redirect:/events?firstParam=$firstParam&secondParam=${convert(thirdParam)}&page=$page"
    }

    @PostMapping("/{reboot}")
    fun rebootEvent(@PathVariable reboot: String): String {
        return "redirect:/events"
    }

    @PostMapping("/search")
    fun performSearch(inputTextExtractor: InputTextExtractor): String {
        return "redirect:/events?secondParam=${convert(inputTextExtractor.name)}"
    }

    fun convert(s: String): String {
        return URLEncoder.encode(s, StandardCharsets.UTF_8)
    }


}