package ru.kpfu.itis.tomatoevents.service

import jakarta.transaction.Transactional
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.repository.UserRepository
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException


@Service
class UserDetailsServiceImpl(
    private val userRepository: UserRepository
) : UserDetailsService {

    @Transactional
    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByUserName(username)
        return user
            ?.let (::UserDetailsImpl )
            ?: throw UsernameNotFoundException("User '$username' not found")
    }

    fun findById(id: Long): User? = userRepository.findById(id).orElse(null)

    fun findAll(): List<User> = userRepository.findAll()

    @Transactional
    fun save(person: User) = userRepository.save(person)


    fun findByUsername(username: String): User {
        return userRepository.findByUserName(username)
            ?: throw UserNotFoundException("User not found with username: $username")
    }
}