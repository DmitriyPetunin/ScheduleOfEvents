package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.Ticket


@Repository
interface TicketRepository: JpaRepository<Ticket, Long> {

    fun findAllByEventId(id: Long):List<Ticket>

}