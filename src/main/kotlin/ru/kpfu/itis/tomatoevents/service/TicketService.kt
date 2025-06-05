package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.Ticket
import ru.kpfu.itis.tomatoevents.repository.TicketRepository


@Service
@Transactional(readOnly = true)
class TicketService(
    private val ticketRepository: TicketRepository
) {

    fun findOne(id: Int): Ticket? = ticketRepository.findById(id).orElse(null)

    @Transactional
    fun save(ticket: Ticket) = ticketRepository.save(ticket)

    fun findAllWhereEventId(eventId: Long): List<Ticket> = ticketRepository.findAllByEventId(eventId)
}