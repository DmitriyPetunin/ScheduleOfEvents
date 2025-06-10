package ru.kpfu.itis.tomatoevents.dto

import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.entity.Price
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.util.toDto


data class TicketDto (
    val id: Long = 0,
    var col: String = "",
    var row: String = "",
    var ownerTicket: User = User.EMPTY,
    var event: EventDto = Event.EMPTY.toDto(),
    var price: Price = Price.EMPTY,
)