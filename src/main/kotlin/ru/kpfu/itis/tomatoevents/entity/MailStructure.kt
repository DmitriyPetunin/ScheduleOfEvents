package ru.kpfu.itis.tomatoevents.entity

data class MailStructure(
    var price: Int = 0,
    var subject: String = "",
    var timeOfPurchase: String = "",
    var place: String = "",
    var eventTimeAndName: String = "",
    var tickets: List<Ticket> = emptyList()
)