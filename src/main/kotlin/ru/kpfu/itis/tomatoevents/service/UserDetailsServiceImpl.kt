package ru.kpfu.itis.tomatoevents.service

import jakarta.transaction.Transactional
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import ru.kpfu.itis.tomatoevents.repository.UserRepository
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl


@Service
class UserDetailsServiceImpl(
    private val userRepository: UserRepository
) : UserDetailsService {
    @Transactional
    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findUserByEmail(username)
        return user
            ?.let (::UserDetailsImpl )
            ?: throw UsernameNotFoundException("User '$username' not found")
    }
}