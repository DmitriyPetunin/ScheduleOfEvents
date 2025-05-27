package ru.kpfu.itis.tomatoevents.service

import jakarta.transaction.Transactional
import lombok.RequiredArgsConstructor
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Service



@Service
@RequiredArgsConstructor
class UserDetailsServiceImpl(

):UserDetailsService {



    @Transactional
    override fun loadUserByUsername(username: String?): UserDetails {
        TODO("Not yet implemented")
    }
}