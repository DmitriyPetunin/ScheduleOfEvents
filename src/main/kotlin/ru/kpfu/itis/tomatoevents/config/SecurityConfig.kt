package ru.kpfu.itis.tomatoevents.config

import lombok.RequiredArgsConstructor
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain

@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
@Configuration
class SecurityConfig {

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
//            .logout{LogoutConfigurer::permitAll}
        return http.build();
    }

    @Bean
    fun passwordEncoder():PasswordEncoder{
        return BCryptPasswordEncoder()
    }
}