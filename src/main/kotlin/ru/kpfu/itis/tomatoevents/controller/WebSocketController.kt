package ru.kpfu.itis.tomatoevents.controller

import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.SendTo
import org.springframework.stereotype.Controller
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker
import ru.kpfu.itis.tomatoevents.dto.ChatMessage
import java.security.Principal

@Controller
class WebSocketController {

    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    fun handleChatMessage(message: ChatMessage, principal: Principal): ChatMessage {
        return message.copy(sender = principal.name)
    }
}