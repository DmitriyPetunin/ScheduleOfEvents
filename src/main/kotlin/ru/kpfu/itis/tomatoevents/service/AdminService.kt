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
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import ru.kpfu.itis.tomatoevents.repository.UserRepository

@Service
class AdminService(
    private val passwordEncoder: PasswordEncoder,
    private val userRepository: UserRepository,
    private val userDetailsService: UserDetailsServiceImpl,
    private val hallsService: HallService,
    private val bankService: BankService
) {

    @PostConstruct
    @Transactional
    fun postConstructAdmin() {
        if (!userRepository.existsByUserName("admin")){
            createAdminUser().run { userDetailsService.save(this) }
        }


        if (hallsService.findAll().isEmpty()) {
            Hall(name = "Большой зал", countSeats = 1060).run {  hallsService.save(this) }
            Hall(name = "Малый зал", countSeats = 390).run {   hallsService.save(this) }
        }

        if (bankService.findAll().isEmpty()) {
            BankCard(
                cardNumber = "2222 2222 2222 2222",
                owner = "IVANOV IVAN",
                description = "test",
                cvc = "123",
                duration = "11/11",
                balance = Int.MAX_VALUE
            ).run { bankService.save(this) }
        }
    }

    @PostConstruct
    @Transactional
    fun postConstructVIP() {
        if (!userRepository.existsByUserName("vip")) {
            createVipUser().run { userDetailsService.save(this) }
        }
    }
    private fun createAdminUser(): User {
        return User(
            userName = "admin",
            email = "admin@example.com",
            password = passwordEncoder.encode("admin"),
            role = Role.ADMIN
        )
    }
    private fun createVipUser(): User {
        return User(
            userName = "vip",
            email = "vip@example.com",
            password = passwordEncoder.encode("vip"),
            role = Role.ADMIN
        )
    }
}
