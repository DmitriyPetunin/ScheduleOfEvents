package ru.kpfu.itis.tomatoevents.util
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import ru.kpfu.itis.tomatoevents.dto.ChatMessageDto
import ru.kpfu.itis.tomatoevents.dto.EventDto
import ru.kpfu.itis.tomatoevents.dto.EventUpdateDto
import ru.kpfu.itis.tomatoevents.dto.HallDto
import ru.kpfu.itis.tomatoevents.entity.ChatMessage
import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.entity.Hall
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
    duration = this.duration,
    hall = this.hall,
    owner = this.owner,
    status = this.status
    )

fun Hall.toDto(): HallDto = HallDto(
    id = this.id,
    name = this.name,
    countSeats = this.countSeats,
    events = this.events
)