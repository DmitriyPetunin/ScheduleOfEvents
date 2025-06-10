package ru.kpfu.itis.tomatoevents.entity

import ru.kpfu.itis.tomatoevents.dto.TicketCreateDto

data class MailStructure(
    var price: Int = 0,
    var subject: String = "",
    var timeOfPurchase: String = "",
    var place: String = "",
    var eventTimeAndName: String = "",
    var tickets: List<TicketCreateDto> = emptyList()
)