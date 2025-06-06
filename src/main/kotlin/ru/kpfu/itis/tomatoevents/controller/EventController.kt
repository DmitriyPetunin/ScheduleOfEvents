package ru.kpfu.itis.tomatoevents.controller

import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import ru.kpfu.itis.tomatoevents.service.EventService
import ru.kpfu.itis.tomatoevents.util.InputTextExtractor
import ru.kpfu.itis.tomatoevents.util.convertListToPage

@Controller
@RequestMapping("/events")
class EventController(
    private val eventService: EventService
) {
    @GetMapping
    fun showEvents(
        @RequestParam(value = "firstParam", required = false, defaultValue = "defaultFirst") firstParam: String,
        @RequestParam(value = "secondParam", required = false, defaultValue = "defaultSecond") thirdParam: String,
        @RequestParam(value = "page", required = false, defaultValue = "0") page: Int,
        @RequestParam(value = "limit", required = false, defaultValue = "6") limit: Int,
        model: Model
    ): String {
        val pageable = PageRequest.of(page, limit)

        var eventList = eventService.findAll()
            .filter { it.status }
            .sortedBy { it.date }

        if (thirdParam != "defaultSecond") {
            eventList = eventService.findAllByCategoryOrName(thirdParam)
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

        model.addAttribute("event", eventPage)
        model.addAttribute("numbers", (0 until eventPage.totalPages).toList())

        model.addAttribute("firstParam", firstParam)
        model.addAttribute("secondParam", thirdParam)
        model.addAttribute("page", page)
        model.addAttribute("search", InputTextExtractor())

        return "scheduleEvents/Events"
    }

}