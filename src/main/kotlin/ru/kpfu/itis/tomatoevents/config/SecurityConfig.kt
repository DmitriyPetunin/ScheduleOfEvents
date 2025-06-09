package ru.kpfu.itis.tomatoevents.config

import lombok.RequiredArgsConstructor
import org.springframework.beans.factory.annotation.Autowired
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
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val userDetailsServiceImpl: UserDetailsServiceImpl
) {


    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { requests ->
                requests
                    .requestMatchers(
                        "/", "/welcome/**", "/welcomeStatic/**",
                        "/css/**", "/js/**", "/images/**",
                        "/scheduleEvents/**", "/scheduleEventsStatic/**",
                        "/events/**", "/base/**", "/baseStatic/**",
                        "/error/**", "/errorStatic/**", "/branding/**",
                        "/test/**", "/registration", "/chat/**", "/ws-chat/**"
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
                    .securityContextRepository(securityContextRepository())
            }
            .csrf { csrf ->
                csrf.disable()  // Временно для тестирования, потом включите
            }

        return http.build()
    }

    @Bean
    fun securityContextRepository(): SecurityContextRepository {
        return HttpSessionSecurityContextRepository().apply {
            setDisableUrlRewriting(true)
            setSpringSecurityContextKey("SPRING_SECURITY_CONTEXT")
        }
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
}