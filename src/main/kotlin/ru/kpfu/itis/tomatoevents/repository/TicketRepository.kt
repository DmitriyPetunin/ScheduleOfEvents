package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.Ticket


@Repository
interface TicketRepository:CrudRepository<Ticket,Int> {

    fun findAllByEventId(id: Long):List<Ticket>

}