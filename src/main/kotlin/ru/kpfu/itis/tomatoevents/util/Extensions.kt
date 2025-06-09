package ru.kpfu.itis.tomatoevents.util
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import ru.kpfu.itis.tomatoevents.dto.ChatMessageDto
import ru.kpfu.itis.tomatoevents.entity.ChatMessage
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