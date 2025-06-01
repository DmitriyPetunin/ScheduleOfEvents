package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.Event
import ru.kpfu.itis.tomatoevents.repository.EventRepository
import java.util.*


@Service
class EventService(
    private val eventRepository: EventRepository
) {

    fun findOne(id:Long) = eventRepository.findEventById(id)


    @Transactional
    fun save(event: Event){
        eventRepository.save(event)
    }

    fun findAll():List<Event> = eventRepository.findAll().toList()


    fun findEventByDateBefore() = eventRepository.findByDateBeforeOrderByDateAsc(Date())

    fun findEventByDateAfter() = eventRepository.findAllByDateAfterOrderByDateAsc(Date())

    @Transactional
    fun deleteEvent(id:Long) = eventRepository.deleteById(id)

    fun findAllByCategoryOrName(name:String):List<Event> {
        return eventRepository.findAllByNameStartingWithOrCategoryStartingWith(name,name)
    }
    @Transactional
    fun updateEvent(id:Long,eventUpdate:Event){
        eventUpdate.id = id
        eventRepository.save(eventUpdate)
    }
}