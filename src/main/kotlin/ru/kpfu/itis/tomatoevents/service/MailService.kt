package ru.kpfu.itis.tomatoevents.service

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import ru.kpfu.itis.tomatoevents.entity.MailStructure

@Service
class MailService @Autowired constructor(
    private val javaMailSender: JavaMailSender,
    private val templateEngine: TemplateEngine
) {
    private val fromMail:String
        get() {
            return "$(TomatoJuice)"
        }


    @Throws(MessagingException::class)
    fun sendMail(mail: String, mailStructure: MailStructure) {
        val message = javaMailSender.createMimeMessage()
        val helper = MimeMessageHelper(message, true)

        Context().apply {
            setVariable("invoiceAmount", mailStructure.price)
            setVariable("timeOfP", mailStructure.timeOfPurchase)
            setVariable("placeEvent", mailStructure.place)
            setVariable("eventDisc", mailStructure.eventTimeAndName)
            setVariable("tickets", mailStructure.tickets)
        }.let { context ->
            val htmlContent = templateEngine.process("payment/check", context)

            helper.apply {
                setFrom(fromMail)
                setTo(mail)
                setSubject(mailStructure.subject)
                setText(htmlContent, true)
            }

            javaMailSender.send(message)
        }
    }
}