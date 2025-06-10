package ru.kpfu.itis.tomatoevents.controller


import jakarta.mail.AuthenticationFailedException
import jakarta.mail.MessagingException
import jakarta.mail.SendFailedException
import org.slf4j.LoggerFactory
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Controller
import org.springframework.transaction.annotation.Transactional
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import ru.kpfu.itis.tomatoevents.dto.TicketCreateDto
import ru.kpfu.itis.tomatoevents.entity.*
import ru.kpfu.itis.tomatoevents.service.*
import ru.kpfu.itis.tomatoevents.exception.EventNotFoundException
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*


@Controller
@RequestMapping("/payment")
class PaymentController(
    private val bankService: BankService,
    private val userService: UserService,
    private val ticketService: TicketService,
    private val mailService: MailService,
    private val eventsService: EventService,
    private val priceService: PriceService
): BaseController(userService = userService) {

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
        val seatIds = seats.split(",").map { it.split(":")[1].toLong() }
        val prices = priceService.findAllByIds(seatIds)
        println("prices")
        prices.map { println(it.price) }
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
    @Transactional
    @PostMapping("/buy/{price}/{eventId}/{seats}")
    fun buy(
        bankCard: BankCard,
        @PathVariable price: Int,
        @PathVariable eventId: Long,
        @PathVariable seats: String,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            logger.info("Starting purchase process for eventId: $eventId, price: $price, seats: $seats")


            logger.info("Retrieved user: ${currentUser.id} (${currentUser.email})")

            validateBankCard(bankCard, eventId, price, currentUser.id)?.let {
                logger.warn("Bank card validation failed: $it")
                return it
            }
            logger.info("Bank card validation passed")

            val event = eventsService.findById(eventId)
            logger.info("Retrieved event: ${event.id} (${event.name})")

            // 3. Создание билетов
            val ticketsDto:List<TicketCreateDto> = createTickets(seats, currentUser, event)
            logger.info("Created ${ticketsDto.size} tickets: ${ticketsDto.map { it.col + it.row }}")

            // 4. Проверка доступности мест
            if (!checkTicket(ticketsDto, eventId)) {
                logger.warn("Ticket availability check failed for seats: $seats")
                return "redirect:/payment?e=$eventId&seats=$seats&error=true&message=..."
            }
            logger.info("Ticket availability confirmed")

            // 5. Сохранение билетов
            val tickets = ticketsDto.map { ticketService.save(it) }
            logger.info("Tickets successfully saved")

            tickets.also {
                currentUser.tickets.addAll(it)
                event.tickets.addAll(it)
            }

            // 6. Оплата
            bankService.pay(bankCard.cardNumber, price)
            logger.info("Payment processed successfully for amount: $price")

            // 7. Отправка подтверждения
            sendConfirmationEmail(currentUser, event, ticketsDto, price)
            logger.info("Confirmation email sent to ${currentUser.email}")

            // 8. Сохранение изменений
            userService.save(currentUser)
            eventsService.save(event)
            logger.info("User and event data updated successfully")

            "redirect:/payment/successful-payment"
        } catch (e: EventNotFoundException) {
            logger.error("Event not found: $eventId", e)
            redirectAttributes.addFlashAttribute("error", "Event not found")
            "redirect:/payment?e=$eventId&seats=$seats"
        } catch (e: Exception) {
            logger.error("Purchase error for eventId: $eventId", e)
            redirectAttributes.addFlashAttribute("error", "Processing error")
            "redirect:/events"
        }
    }


    private fun checkTicket(tickets: List<TicketCreateDto>, eventId: Long): Boolean {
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
    ): List<TicketCreateDto> {
        return try {
            // 1. Разбиваем строку и извлекаем priceIds
            val seatPricePairs = seats.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .mapNotNull { seat ->
                    try {
                        val parts = seat.split(":")
                        require(parts.size == 2) { "Invalid seat format" }

                        val seatInfo = parts[0].trim()
                        val priceId = parts[1].trim().toLong()

                        seatInfo to priceId
                    } catch (e: Exception) {
                        logger.error("Invalid seat format: '$seat'", e)
                        null
                    }
                }

            if (seatPricePairs.isEmpty()) {
                logger.warn("No valid seats provided in input: '$seats'")
                return emptyList()
            }

            // 2. Получаем все уникальные priceIds
            val priceIds = seatPricePairs.map { it.second }.distinct()
            val pricesById = priceService.findAllByIds(priceIds).associateBy { it.id }

            // 3. Создаем билеты
            seatPricePairs.mapNotNull { (seatInfo, priceId) ->
                try {
                    val price = pricesById[priceId] ?: run {
                        logger.warn("Price not found for id: $priceId")
                        return@mapNotNull null
                    }

                    val seatParts = seatInfo.split(" ")
                    require(seatParts.size == 2) { "Invalid seat info format" }

                    val (col, row) = seatParts

                    TicketCreateDto(
                        row = row.trim(),
                        col = col.trim(),
                        ownerTicket = user,
                        event = event,
                        price = price
                    )
                } catch (e: Exception) {
                    logger.error("Failed to create ticket for seat: '$seatInfo'", e)
                    null
                }
            }
        } catch (e: Exception) {
            logger.error("Error in createTickets for seats: '$seats'", e)
            emptyList()
        }
    }

    private fun sendConfirmationEmail(
        user: User,
        event: Event,
        tickets: List<TicketCreateDto>,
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