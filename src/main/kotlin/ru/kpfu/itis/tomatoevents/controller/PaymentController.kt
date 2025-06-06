package ru.kpfu.itis.tomatoevents.controller


import jakarta.mail.AuthenticationFailedException
import jakarta.mail.MessagingException
import jakarta.mail.SendFailedException
import org.slf4j.LoggerFactory
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import ru.kpfu.itis.tomatoevents.entity.*
import ru.kpfu.itis.tomatoevents.service.*
import ru.kpfu.itis.tomatoevents.exception.EventNotFoundException
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*


@Controller
@RequestMapping("/payment")
class PaymentController(
    private val bankService: BankService,
    private val userDetailsService: UserDetailsServiceImpl,
    private val ticketService: TicketService,
    private val mailService: MailService,
    private val eventsService: EventService,
    private val priceService: PriceService
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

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
        val seatIds = seats.split(",").map { it.split(":")[1].toInt() }
        val prices = priceService.findAllByIds(seatIds)
        val totalPrice = prices.sumOf { it.price }

        model.apply {
            addAttribute("bankCard", BankCard())
            addAttribute("amount", totalPrice)
            addAttribute("event_id", eventId)
            addAttribute("seats", seats)
            addAttribute("message", message)
            addAttribute("error", isError != null)
        }

        return "payment/show"
    }

    @GetMapping("/successful-payment")
    fun successPage(): String = "success/successfulPayment"

    @PostMapping("/buy/{price}/{eventId}/{seats}")
    fun buy(
        bankCard: BankCard,
        @PathVariable price: Int,
        @PathVariable eventId: Long,
        @PathVariable seats: String,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            val authentication = SecurityContextHolder.getContext().authentication
            val user = (authentication.principal as UserDetails).let {
                userDetailsService.findByUsername(it.username)
            }

            // 1. Валидация карты
            validateBankCard(bankCard, eventId, price, user.id)?.let { return it }

            // 2. Получение события
            val event = eventsService.findById(eventId)

            // 3. Создание билетов
            val tickets = createTickets(seats, user, event)

            // 4. Проверка доступности мест
            if (!checkTicket(tickets, eventId)) {
                return "redirect:/payment?e=$eventId&seats=$seats&error=true&message=..."
            }

            // 5. Сохранение билетов
            tickets.forEach { ticketService.save(it) }

            // 6. Оплата
            bankService.pay(bankCard.cardNumber, price)

            // 7. Отправка подтверждения
            sendConfirmationEmail(user, event, tickets, price)

            // 8. Сохранение изменений
            userDetailsService.save(user)
            eventsService.save(event)
            "redirect:/payment/successful-payment"
        } catch (e: UserNotFoundException) {
            redirectAttributes.addFlashAttribute("error", "User not found")
            "redirect:/login"
        } catch (e: EventNotFoundException) {
            redirectAttributes.addFlashAttribute("error", "Event not found")
            "redirect:/payment?e=$eventId&seats=$seats"
        } catch (e: Exception) {
            logger.error("Purchase error", e)
            redirectAttributes.addFlashAttribute("error", "Processing error")
            "redirect:/events"
        }
    }

    private fun checkTicket(tickets: List<Ticket>, eventId: Long): Boolean {
        val ticketsDB = ticketService.findAllWhereEventId(eventId)
            .map { "${it.row} ${it.col}" }
            .toHashSet()

        return tickets.none { ticket ->
            "${ticket.row} ${ticket.col}" in ticketsDB
        }
    }

    private fun validateBankCard(
        bankCard: BankCard,
        eventId: Long,
        price: Int,
        userId: Long
    ): String? {

        val bCard = bankService.findByCardNumber(bankCard.cardNumber)

        return when {
            bCard.cvc != bankCard.cvc ||
                    bCard.duration != bankCard.duration ||
                    bCard.owner != bankCard.owner ->
                "redirect:/payment?a=$price&u=$userId&e=$eventId&error=true"

            bCard.balance < price ->
                "redirect:/payment?a=$price&u=$userId&e=$eventId&error=true"

            else -> null
        }
    }

    private fun createTickets(
        seats: String,
        user: User,
        event: Event
    ): List<Ticket> {
        val priceIds = seats.split(",")
            .map { seat ->
                seat.split(":")[1].toInt()
            }
            .distinct()

        val pricesById = priceService.findAllByIds(priceIds)
            .associateBy { it.id }

        return seats.split(",")
            .mapNotNull { seat ->
                val (seatInfo, priceIdStr) = seat.split(":")
                val priceId = priceIdStr.toInt()

                pricesById[priceId]?.let { price ->
                    val (row, col) = seatInfo.split(" ")
                    Ticket(
                        row = row,
                        col = col,
                        ownerTicket = user,
                        event = event,
                        price = price
                    ).also {
                        user.tickets.add(it)
                        event.tickets.add(it)
                    }
                }
            }
    }

    private fun sendConfirmationEmail(
        user: User,
        event: Event,
        tickets: List<Ticket>,
        price: Int
    ) {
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

        user.email.let { email ->
            try {
                mailService.sendMail(email, mailStructure)
            } catch (e: MessagingException) {
                when (e.cause) {
                    is AuthenticationFailedException -> logger.info("Auth failed")
                    is SendFailedException -> logger.error("Invalid recipient")
                    else -> logger.error("Failed to send email to $email", e)
                }
            }
        }
    }
}