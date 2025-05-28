package ru.kpfu.itis.tomatoevents.security

import lombok.Getter
import lombok.RequiredArgsConstructor
import org.hibernate.bytecode.enhance.internal.tracker.SimpleCollectionTracker
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import ru.kpfu.itis.tomatoevents.entity.User
import java.util.Collections


@Getter
@RequiredArgsConstructor
class UserDetailsImpl(
    private val user: User
): UserDetails {


    override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
        return Collections.singletonList(SimpleGrantedAuthority(user.role.name))
    }

    override fun getPassword(): String = user.password


    override fun getUsername(): String  = user.userName
}