package ru.kpfu.itis.tomatoevents.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.*

fun LocalDate.atTimeToDate(time: LocalTime): Date {
    return Date.from(
        this.atTime(time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
    )
}

fun Date.toLocalDate(): LocalDate {
    return this.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
}

fun Date.toLocalTime(): LocalTime {
    return this.toInstant().atZone(ZoneId.systemDefault()).toLocalTime()
}