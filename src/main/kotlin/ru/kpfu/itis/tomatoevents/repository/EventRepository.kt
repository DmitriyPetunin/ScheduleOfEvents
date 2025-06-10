package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.Event
import java.util.Date


@Repository
interface EventRepository : JpaRepository<Event, Long> {

    fun findAllByNameStartingWith(name: String): List<Event>

    fun findAllByCategoryIsStartingWith(category: String): List<Event>

    fun findAllByNameStartingWithOrCategoryStartingWith(name: String, category: String): List<Event>

    fun findAllByDateAfterOrderByDateAsc(date: Date): List<Event>

    fun findByDateBeforeOrderByDateAsc(date: Date): List<Event>

    @Query(
        """
    SELECT e FROM Event e
    WHERE e.category = :category AND (
        SELECT COUNT(t.id) FROM Ticket t
        WHERE t.event.id = e.id AND t.ownerTicket IS NOT NULL
    ) = (
        SELECT MAX(COUNT(t2.id)) FROM Ticket t2
        JOIN t2.event e2
        WHERE t2.ownerTicket IS NOT NULL AND e2.category = :category
        GROUP BY e2.id
    )
"""
    )
    fun findMostPopularEventsInCategory(
        @Param("category")  category:String
    ): List<Event>


}