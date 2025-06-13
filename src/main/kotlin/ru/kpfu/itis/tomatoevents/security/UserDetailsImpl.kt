package ru.kpfu.itis.tomatoevents.security

import lombok.Getter
import lombok.RequiredArgsConstructor
import org.hibernate.bytecode.enhance.internal.tracker.SimpleCollectionTracker
import org.slf4j.LoggerFactory
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import ru.kpfu.itis.tomatoevents.entity.User
import java.util.Collections


@Getter
class UserDetailsImpl(
    val user: User
): UserDetails {

    private val logger = LoggerFactory.getLogger(this::class.java)

    override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
        logger.info("Current user role: ${user.role.name}")
        return Collections.singletonList(SimpleGrantedAuthority(user.role.name))
    }

    override fun getPassword(): String = user.password


    override fun getUsername(): String = user.userName
}