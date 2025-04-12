package ru.kpfu.itis.tomatoevents

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class TomatoEventsApplication

fun main(args: Array<String>) {
    runApplication<TomatoEventsApplication>(*args)
}
