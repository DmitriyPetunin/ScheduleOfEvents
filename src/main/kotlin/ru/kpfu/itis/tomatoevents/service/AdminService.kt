package ru.kpfu.itis.tomatoevents.service

import jakarta.annotation.PostConstruct
import lombok.RequiredArgsConstructor
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.BankCard
import ru.kpfu.itis.tomatoevents.entity.Hall
import ru.kpfu.itis.tomatoevents.entity.Role
import ru.kpfu.itis.tomatoevents.entity.User

@Service
@RequiredArgsConstructor
class AdminService(
    private val passwordEncoder: PasswordEncoder,
    private val userDetailsService: UserDetailsServiceImpl,
    private val hallsService: HallService,
    private val bankService: BankService
) {

    @PostConstruct
    @Transactional
    fun postConstructAdmin() {
        if (userDetailsService.findByUsername("admin") == null) {
            User().apply {
                userName = "admin"
                password = passwordEncoder.encode("admin")
                role = Role.ADMIN
                userDetailsService.save(this)
            }
        }

        if (hallsService.findAll().isEmpty()) {
            Hall(name = "Большой зал")
                .apply {
                    countSeats = 1060
                    hallsService.save(this)
                }
            Hall(name = "Малый зал")
                .apply {
                    countSeats = 390
                    hallsService.save(this)
                }
        }

        if (bankService.findAll().isEmpty()) {
            BankCard(
                cardNumber = "2222 2222 2222 2222",
                owner = "IVANOV IVAN",
                description = "test",
                cvc = "123",
                duration = "11/11",
                balance = Int.MAX_VALUE
            ).also { bankService.save(it) }
        }
    }

    @PostConstruct
    @Transactional
    fun postConstructVIP() {
        if (userDetailsService.findByUsername("vip") == null) {
            User().apply {
                userName = "vip"
                password = passwordEncoder.encode("vip")
                role = Role.VIP
                userDetailsService.save(this)
            }
        }
    }
}