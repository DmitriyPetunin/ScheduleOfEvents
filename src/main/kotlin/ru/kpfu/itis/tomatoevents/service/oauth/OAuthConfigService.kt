package ru.kpfu.itis.tomatoevents.service.oauth

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import ru.kpfu.itis.tomatoevents.OAuthConfig


@Service
class OAuthConfigService(
    private val objectMapper: ObjectMapper
) {
    private val config by lazy { loadConfig() }

    fun getGoogleConfig(): GoogleConfig {
        return GoogleConfig(
            clientId = config.web.clientId,
            clientSecret = config.web.clientSecret,
            redirectUri = "http://localhost:8080/oauth/google/callback"
        )
    }

    data class GoogleConfig(
        val clientId: String,
        val clientSecret: String,
        val redirectUri: String
    )

    private fun loadConfig(): OAuthConfig {
        val resource = ClassPathResource("oauth-config.json")
        return resource.inputStream.use {
            objectMapper.readValue(it, OAuthConfig::class.java)
        }
    }
}