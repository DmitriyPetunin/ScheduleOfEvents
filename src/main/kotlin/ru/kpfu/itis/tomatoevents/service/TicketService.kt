package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.dto.TicketCreateDto
import ru.kpfu.itis.tomatoevents.entity.Ticket
import ru.kpfu.itis.tomatoevents.repository.TicketRepository
import ru.kpfu.itis.tomatoevents.exception.TicketNotFoundException


@Service
@Transactional(readOnly = true)
class TicketService(
    private val ticketRepository: TicketRepository
) {

    fun findById(id: Long): Ticket? = ticketRepository.findById(id).orElseThrow{
        TicketNotFoundException(message = "")
    }

    @Transactional
    fun save(ticket: TicketCreateDto):Ticket {
        return with(ticket){
            ticketRepository.save(
                Ticket(
                    row = row,
                    col = col,
                    ownerTicket = ownerTicket,
                    event = event,
                    price = price
                )
            )
        }
    }

    fun findAllWhereEventId(eventId: Long): List<Ticket> = ticketRepository.findAllByEventId(eventId)
}