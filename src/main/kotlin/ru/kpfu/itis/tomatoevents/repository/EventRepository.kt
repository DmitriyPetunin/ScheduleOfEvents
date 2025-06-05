package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.Event
import java.util.Date


@Repository
interface EventRepository: JpaRepository<Event, Long> {

    fun findEventById(id:Long):Event

    fun findAllByNameStartingWith(name:String):List<Event>

    fun findAllByCategoryIsStartingWith(category:String):List<Event>

    fun findAllByNameStartingWithOrCategoryStartingWith(name:String,category:String):List<Event>

    fun findAllByDateAfterOrderByDateAsc(date:Date):List<Event>

    fun findByDateBeforeOrderByDateAsc(date: Date):List<Event>


}