package ru.kpfu.itis.tomatoevents.controller

import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ResponseBody
import ru.kpfu.itis.tomatoevents.dto.ChatMessageDto
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl
import ru.kpfu.itis.tomatoevents.service.ChatMessageService
import ru.kpfu.itis.tomatoevents.service.UserService
import ru.kpfu.itis.tomatoevents.util.toDto
import kotlin.random.Random

@Controller
class ChatController(
    private val messagingTemplate: SimpMessagingTemplate,
    private val chatMessageService: ChatMessageService,
    private val userService: UserService,
) {
    @GetMapping("/chat")
    fun showChatPage(model: Model): String {
        val authentication = SecurityContextHolder.getContext().authentication
        val principal = authentication?.principal
        
        // Если пользователь авторизован, используем его имя
        if (principal is UserDetailsImpl) {
            println("зашли в условие")
            val currentUser = userService.findById(principal.user.id)
            model.addAttribute("currentUserName", currentUser.userName)
        } else {
            // Если пользователь не авторизован, используем имя "Гость"
            model.addAttribute("currentUserName", "Гость + ${Random.nextLong()}")
        }

        val messages = chatMessageService.getAllMessages()
        model.addAttribute("messages", messages)

        return "chat/chat"
    }

    @MessageMapping("/chat.send")
    fun sendMessage(@Payload dto: ChatMessageDto) {
        try {
            val savedMessage = chatMessageService.saveMessage(dto)
            // Отправляем сообщение всем пользователям
            messagingTemplate.convertAndSend("/topic/messages", savedMessage.toDto())
        } catch (e: Exception) {
            // Отправляем сообщение об ошибке клиенту
            messagingTemplate.convertAndSend("/topic/errors", mapOf(
                "error" to "Failed to save message: ${e.message}"
            ))
        }
    }
    @GetMapping("/api/chat/messages")
    @ResponseBody
    fun getAllMessages(): List<ChatMessageDto> {
        return chatMessageService.getAllMessages()
    }
}