package ru.kpfu.itis.tomatoevents.dto

import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.entity.Price
import ru.kpfu.itis.tomatoevents.entity.User

data class TicketCreateDto (
    val row:String,
    val col:String ,
    val ownerTicket: User,
    val event:Event,
    val price:Price,
)