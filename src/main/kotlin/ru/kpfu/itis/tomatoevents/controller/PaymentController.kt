package ru.kpfu.itis.tomatoevents.controller


import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kpfu.itis.tomatoevents.entity.BankCard
import ru.kpfu.itis.tomatoevents.entity.MailStructure
import ru.kpfu.itis.tomatoevents.entity.Ticket
import ru.kpfu.itis.tomatoevents.service.*

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;


@Controller
@RequiredArgsConstructor
@RequestMapping("/payment")
class PaymentController(
    private val bankService: BankService,
    private val userDetailsService: UserDetailsServiceImpl,
    private val ticketService: TicketService,
    private val mailService: MailService,
    private val eventsService: EventService,
    private val priceService: PriceService
) {

    @GetMapping
    fun showPage(
        model: Model,
        @RequestParam("seats") seats: String,
        @RequestParam("e") eventId: Int,
        @RequestParam(value = "error", required = false) isError: String?,
        @RequestParam(
            value = "message",
            required = false,
            defaultValue = " Введены неправильные данные, попробуйте еще раз!"
        ) message: String
    ): String {
        val price = seats.split(",")
            .sumOf { seat ->
                val currentSeat = seat.split(":")
                priceService.findOne(currentSeat[1].toInt()).price
            }

        model.apply {
            addAttribute("bankCard", BankCard())
            addAttribute("amount", price)
            addAttribute("event_id", eventId)
            addAttribute("seats", seats)
            addAttribute("message", message)
            addAttribute("error", isError != null)
        }

        return "payment/show"
    }

    @GetMapping("/successful-payment")
    fun successPage(): String = "success/successfulPayment"

    @PostMapping("/buy/{price}/{event}/{seats}")
    fun buy(
        bankCard: BankCard,
        @PathVariable("price") price: Int,
        @PathVariable("event") eventId: Long,
        @PathVariable("seats") seats: String
    ): String {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails
        val user = userDetailsService.findByUsername(userDetails.username)!!
        val eventDB = eventsService.findOne(eventId)


        if (bankCard == null) {
            return "redirect:/payment?e=$eventId&seats=$seats&error=true"
        }

        val bCard = bankService.findByCardNumber(bankCard.cardNumber)
            ?: return "redirect:/payment?e=$eventId&seats=$seats&error=true"

        if (bCard.cvc != bankCard.cvc ||
            bCard.duration != bankCard.duration ||
            bCard.owner != bankCard.owner) {
            return "redirect:/payment?a=$price&u=${user.id}&e=$eventId&error=true"
        }

        if (bCard.balance < price) {
            return "redirect:/payment?a=$price&u=${user.id}&e=$eventId&error=true"
        }

        val tickets = seats.split(",")
            .map { seat ->
                val currentSeat = seat.split(":")
                val price1 = priceService.findOne(currentSeat[1].toInt())
                Ticket(
                    row = currentSeat[0].split(" ")[0],
                    col = currentSeat[0].split(" ")[1],
                    ownerTicket = user,
                    event = eventDB,
                    price = price1
                ).also {
                    user.tickets.add(it)
                    eventDB.tickets.add(it)
                }
            }

        if (!checkTicket(tickets, eventId)) {
            return "redirect:/payment?e=$eventId&seats=$seats&error=true&message=Unfortunately, one of the seats has already been purchased :("
        }

        tickets.forEach { ticketService.save(it) }

        val event = eventsService.findOne(eventId)
        val mailStructure = MailStructure().apply {
            this.price = price
            place = event.hall.name
            eventTimeAndName = LocalDateTime.ofInstant(event.date.toInstant(), ZoneId.of("Europe/Moscow"))
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) + " " + event.name
            timeOfPurchase = LocalDateTime.ofInstant(Date().toInstant(), ZoneId.of("Europe/Moscow"))
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
            subject = "SheduleOfEvents"
            this.tickets = tickets
        }

        bankService.pay(bankCard.cardNumber, price)

        user.email?.let { email ->
            try {
                mailService.sendMail(email, mailStructure)
            } catch (e: MessagingException) {
                e.printStackTrace()
            }
        }

        userDetailsService.save(user)
        eventsService.save(eventDB)

        return "redirect:/payment/successful-payment"
    }

    private fun checkTicket(tickets: List<Ticket>, eventId: Long): Boolean {
        val ticketsDB = ticketService.findAllWhereEventId(eventId)
            .map { "${it.row} ${it.col}" }
            .toHashSet()

        return tickets.none { ticket ->
            "${ticket.row} ${ticket.col}" in ticketsDB
        }
    }
}