package ru.kpfu.itis.tomatoevents.controller

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.servlet.http.HttpSession
import org.slf4j.LoggerFactory
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.authentication.RememberMeServices
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.postForEntity
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import ru.kpfu.itis.tomatoevents.entity.Role
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.service.UserService
import ru.kpfu.itis.tomatoevents.service.oauth.OAuthConfigService
import java.util.*

@Controller
@RequestMapping("/oauth")
class OAuthController(
    private val oAuthConfigService: OAuthConfigService,
    private val userService: UserService,
    private val restTemplate: RestTemplate,
    private val rememberMeServices: RememberMeServices,
    private val passwordEncoder: PasswordEncoder
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping("/google")
    fun googleAuth(session: HttpSession): String {
        val state = UUID.randomUUID().toString()
        session.setAttribute("oauth_state", state)
        val config = oAuthConfigService.getGoogleConfig()

        val authUrl = """https://accounts.google.com/o/oauth2/v2/auth?
            |client_id=${config.clientId}&
            |redirect_uri=${config.redirectUri}&
            |response_type=code&
            |scope=email+profile&
            |access_type=offline&
            |state=$state""".trimMargin().replace("\n", "")

        logger.info("[OAuth] Redirecting to Google auth URL with state: {}", state)
        return "redirect:$authUrl"
    }

    @GetMapping("/google/callback")
    fun googleCallback(
        @RequestParam(required = false) code: String?,
        @RequestParam(required = false) error: String?,
        @RequestParam(required = false) state: String?,
        request: HttpServletRequest,
        response: HttpServletResponse,
        session: HttpSession,
        redirectAttributes: RedirectAttributes,
        model: Model
    ): String {
        try {
            val savedState = session.getAttribute("oauth_state") as String?
            if (savedState == null || savedState != state) {
                logger.error("[OAuth] Invalid state parameter. Expected: {}, Got: {}", savedState, state)
                redirectAttributes.addFlashAttribute("error", "Ошибка безопасности при аутентификации")
                return "redirect:/auth/login"
            }
            session.removeAttribute("oauth_state")

            if (error != null) {
                logger.warn("[OAuth] User cancelled authentication. Error: {}", error)
                redirectAttributes.addFlashAttribute("error", "Авторизация была отменена")
                return "redirect:/auth/login"
            }

            if (code == null) {
                logger.error("[OAuth] No authorization code received")
                redirectAttributes.addFlashAttribute("error", "Не получен код авторизации")
                return "redirect:/auth/login"
            }

            logger.info("[OAuth] Received callback from Google with code: {}", code)

            val tokenUrl = "https://oauth2.googleapis.com/token"

            val config = oAuthConfigService.getGoogleConfig()
            // Create request body
            val tokenRequestBody = mapOf(
                "client_id" to config.clientId,
                "client_secret" to config.clientSecret,
                "code" to code,
                "redirect_uri" to config.redirectUri,
                "grant_type" to "authorization_code"
            )

            logger.info(
                "[OAuth] Exchanging code for tokens. Token URL: {}, Request body: {}",
                tokenUrl,
                tokenRequestBody
            )

            val tokenHeaders = HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }
            val tokenRequest = HttpEntity(tokenRequestBody, tokenHeaders)

            val tokenResponse = restTemplate.postForEntity<Map<String, Any>>(
                tokenUrl,
                tokenRequest,
                Map::class.java
            )

            if (tokenResponse.statusCode.is2xxSuccessful && tokenResponse.body != null) {
                val accessToken = tokenResponse.body!!["access_token"] as String
                logger.info("[OAuth] Successfully obtained access token")

                val userInfoHeaders = HttpHeaders().apply {
                    setBearerAuth(accessToken)
                }
                val userInfoEntity = HttpEntity<Any>(userInfoHeaders)

                val userInfoResponse = restTemplate.exchange(
                    "https://www.googleapis.com/oauth2/v2/userinfo",
                    HttpMethod.GET,
                    userInfoEntity,
                    Map::class.java
                )

                if (userInfoResponse.statusCode.is2xxSuccessful && userInfoResponse.body != null) {
                    val userInfo = userInfoResponse.body!!
                    val email = userInfo["email"] as String
                    val emailVerified = userInfo["verified_email"] as? Boolean ?: false
                    val name = userInfo["name"] as? String
                    val surname = userInfo["family_name"] as? String

                    logger.info(
                        "[OAuth] Got user info from Google - email: {}, verified: {}, name: {}, surname: {}",
                        email, emailVerified, name, surname
                    )

                    if (!emailVerified) {
                        logger.error("[OAuth] Email not verified: {}", email)
                        redirectAttributes.addFlashAttribute("error", "Email не подтвержден в Google")
                        return "redirect:/auth/login"
                    }

                    val user = userService.findByEmail(email)
                    if (user != null) {
                        logger.info("[OAuth] User exists, logging in")
                        val authentication = UsernamePasswordAuthenticationToken(
                            user.email,
                            null,
                            listOf(SimpleGrantedAuthority("ROLE_${user.role.name}"))
                        )
                        logger.info("[OAuth] Setting security context")
                        SecurityContextHolder.getContext().authentication = authentication

                        logger.info("[OAuth] Calling rememberMeServices")
                        rememberMeServices.loginSuccess(request, response, authentication)

                        logger.info("[OAuth] Redirecting to home page")
                        return "redirect:/"
                    } else {
                        logger.info("[OAuth] User not found, creating new user")
                        User(
                            email = email,
                            userName = email.substringBefore('@'),
                            firstName = name,
                            lastName = surname,
                            role = Role.USER,
                            password = passwordEncoder.encode(UUID.randomUUID().toString())
                        ).let { userService.save(it) }
                    }
                } else {
                    logger.error(
                        "[OAuth] Failed to get user info. Status: {}, Body: {}",
                        userInfoResponse.statusCode, userInfoResponse.body
                    )
                    redirectAttributes.addFlashAttribute("error", "Не удалось получить информацию о пользователе")
                }
            } else {
                logger.error(
                    "[OAuth] Failed to exchange code for token. Status: {}, Body: {}",
                    tokenResponse.statusCode, tokenResponse.body
                )
                redirectAttributes.addFlashAttribute("error", "Не удалось получить токен доступа")
            }

            return "redirect:/login"

        } catch (e: Exception) {
            logger.error("[OAuth] Error during Google OAuth process", e)
            redirectAttributes.addFlashAttribute("error", "Ошибка при аутентификации через Google: ${e.message}")
            return "redirect:/login"
        }
    }

}