package ru.kpfu.itis.tomatoevents.service

import jakarta.transaction.Transactional
import lombok.RequiredArgsConstructor
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.repository.UserRepository
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl


@Service
@RequiredArgsConstructor
class UserDetailsServiceImpl(
    private val userRepository: UserRepository
) : UserDetailsService {

    @Transactional
    override fun loadUserByUsername(username: String): UserDetails {
        return userRepository.findByUserName(username)?.let ( ::UserDetailsImpl )
            ?: throw UsernameNotFoundException("Not found user")
    }

    fun findByUserName(username: String):User? {
        return userRepository.findByUserName(username)
    }

}