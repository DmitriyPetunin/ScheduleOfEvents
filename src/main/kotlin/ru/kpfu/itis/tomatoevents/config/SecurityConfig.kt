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
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl

@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
@Configuration
class SecurityConfig (
    private val userDetailsServiceImpl: UserDetailsServiceImpl
) {


    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { request ->
                request
                    .requestMatchers(
                        "/", "/welcome/**", "/welcomeStatic/**",
                        "/scheduleEvents/**", "/scheduleEventsStatic/**", "/events/**",
                        "/base/**", "/baseStatic/**",
                        "/error/**", "/errorStatic/**",
                        "/branding/**"
                    ).permitAll()
                    .requestMatchers("/security/**", "/securityStatic/**", "/registration", "/login").anonymous()
                    .anyRequest().authenticated()
            }
            .formLogin { login ->login
                .loginPage("/login")
                .successForwardUrl("/")
                .permitAll()
            }
            .logout { it.permitAll() }

        return http.build();
    }

    @Bean
    fun passwordEncoder():PasswordEncoder{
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