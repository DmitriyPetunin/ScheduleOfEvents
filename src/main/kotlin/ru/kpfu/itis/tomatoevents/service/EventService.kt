package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.entity.Price
import ru.kpfu.itis.tomatoevents.repository.EventRepository
import ru.kpfu.itis.tomatoevents.exception.EventNotFoundException
import java.util.*


@Service
class EventService(
    private val eventRepository: EventRepository
) {

    fun findById(id:Long):Event {
        return eventRepository.findById(id).orElseThrow{
            EventNotFoundException("Event not found with id: $id")
        }
    }

    @Transactional
    fun save(event: Event) = eventRepository.save(event)


    fun findAll():List<Event> = eventRepository.findAll()


    fun findEventByDateBefore() = eventRepository.findByDateBeforeOrderByDateAsc(Date())

    fun findEventByDateAfter() = eventRepository.findAllByDateAfterOrderByDateAsc(Date())

    @Transactional
    fun deleteEvent(id:Long) = eventRepository.deleteById(id)

    fun findAllByCategoryOrName(name:String):List<Event> {
        return eventRepository.findAllByNameStartingWithOrCategoryStartingWith(name,name)
    }
    @Transactional
    fun updateEvent(eventUpdate:Event):Event {
        val event = eventRepository.save(eventUpdate)
        return event
    }

    @Transactional
    fun updateEventPrices(eventId: Long, newPrices: List<Int>) {
        val event = findById(eventId)
        event.prices.clear()
        newPrices.forEach { priceValue ->
            event.prices.add(Price(price = priceValue, ownerEvent = event))
        }
        save(event)
    }
}