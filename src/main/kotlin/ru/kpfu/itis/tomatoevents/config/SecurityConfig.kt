package ru.kpfu.itis.tomatoevents.config

import lombok.RequiredArgsConstructor
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.RememberMeServices
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.client.RestTemplate
import ru.kpfu.itis.tomatoevents.OAuthConfig
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl
import ru.kpfu.itis.tomatoevents.service.oauth.OAuthConfigService

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val userDetailsServiceImpl: UserDetailsServiceImpl,
    private val oAuthConfigService: OAuthConfigService
) {


    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { requests ->
                requests
                    .requestMatchers(
                        "/", "/welcome/**", "/welcomeStatic/**","/oauth/**",
                        "/css/**", "/js/**", "/images/**",
                        "/scheduleEvents/**", "/scheduleEventsStatic/**",
                        "/events/**", "/base/**", "/baseStatic/**",
                        "/error/**", "/errorStatic/**", "/branding/**",
                        "/test/**", "/registration", "/chat/**", "/ws-chat/**","/api/users/**"
                    ).permitAll()
                    .requestMatchers("/login", "/security/**", "/securityStatic/**").anonymous()
                    .anyRequest().authenticated()
            }
            .formLogin { form ->
                form
                    .loginPage("/login")
                    .defaultSuccessUrl("/")
                    .permitAll()
            }
            .logout { logout ->
                logout
                    .logoutSuccessUrl("/login?logout")
                    .permitAll()
            }
            .securityContext { securityContext ->
                securityContext
                    .requireExplicitSave(false)
            }
            .rememberMe { rememberMe ->
                rememberMe
                    .rememberMeServices(rememberMeServices())
                    .userDetailsService(userDetailsServiceImpl)
            }

        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }

    @Bean
    fun authenticationManager(http: HttpSecurity): AuthenticationManager {
        val authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder::class.java)
        authenticationManagerBuilder
            .userDetailsService(userDetailsServiceImpl)
            .passwordEncoder(passwordEncoder())

        return authenticationManagerBuilder.build()
    }

    @Bean
    fun rememberMeServices(): RememberMeServices {
        val config = oAuthConfigService.getGoogleConfig()
        val rememberMeService = TokenBasedRememberMeServices(
            config.clientSecret,
            userDetailsServiceImpl
        )
        rememberMeService.setCookieName("remember-me-cookie")
        rememberMeService.setTokenValiditySeconds(1209600) // 2 недели
        rememberMeService.setAlwaysRemember(true)

        return rememberMeService
    }
}