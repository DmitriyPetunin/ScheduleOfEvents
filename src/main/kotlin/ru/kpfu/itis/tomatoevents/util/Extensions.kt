package ru.kpfu.itis.tomatoevents.util
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import ru.kpfu.itis.tomatoevents.dto.*
import ru.kpfu.itis.tomatoevents.entity.*
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDateTime
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoField
import java.util.*
import kotlin.math.min


fun LocalDateTime.format():String = this.format(englishDateFormatter)

private val daysLookup = (1..31).associate { it.toLong() to  getOrdinal(it) }

private val englishDateFormatter = DateTimeFormatterBuilder()
    .appendPattern("yyyy-MM-dd")
    .appendLiteral(" ")
    .appendText(ChronoField.DAY_OF_MONTH, daysLookup)
    .appendLiteral(" ")
    .appendPattern("yyyy")
    .toFormatter(Locale.ENGLISH)

private fun getOrdinal(n: Int) = when {
    n in 11..13 -> "${n}th"
    n % 10 == 1 -> "${n}st"
    n % 10 == 2 -> "${n}nd"
    n % 10 == 3 -> "${n}rd"
    else -> "${n}th"
}

fun <T> convertListToPage(list: List<T>, pageable: Pageable): Page<T> {
    val start = pageable.offset.toInt()
    val end = min((start + pageable.pageSize), list.size)
    return PageImpl(list.subList(start, end), pageable, list.size.toLong())
}
fun ChatMessage.toDto() = ChatMessageDto(
    content = this.content,
    senderName = this.senderName,
    timestamp = this.timestamp.toInstant()
)

fun User.toUserDto():UserDto = UserDto(
    id = this.id,
    userName = this.userName,
    email = this.email
)


fun Ticket.toTicketDto(): TicketDto = TicketDto(
    id = this.id,
    col = this.col,
    row = this.row,
    ownerTicket = this.ownerTicket,
    event = this.event.toDto(),
    price = this.price
)


fun Event.toUpdateDto(): EventUpdateDto = EventUpdateDto(
    id = this.id,
    name = this.name,
    description = this.description,
    hallId = this.hall.id,
    duration = this.duration,
    eventDate = this.date.toLocalDate(),
    eventTime = this.date.toLocalTime(),
)
fun Event.toDto(): EventDto = EventDto(
    id = this.id,
    name = this.name,
    description = this.description,
    category = this.category,
    age = this.age,
    eventDate = this.date.toLocalDate(),
    eventTime = this.date.toLocalTime(),
    duration = this.duration,
    hall = this.hall.toDto(),
    status = this.status
    )

fun Hall.toDto(): HallDto = HallDto(
    id = this.id,
    name = this.name,
    countSeats = this.countSeats,
    events = this.events
)