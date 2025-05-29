package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.repository.TicketRepository


@Service
class TicketService(
    private val ticketRepository: TicketRepository
) {


    @Transactional
    fun save(){}


    fun findAllWhereEventId(id:Long) = ticketRepository.findAllByEventId(id)

}