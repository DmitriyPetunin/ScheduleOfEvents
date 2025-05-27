package ru.kpfu.itis.tomatoevents.util

import lombok.RequiredArgsConstructor
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Component
import org.springframework.validation.Errors
import org.springframework.validation.Validator
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl


@Component
@RequiredArgsConstructor
class UserValidator(

):Validator {
    val userDetailsService = UserDetailsServiceImpl()


    override fun supports(clazz: Class<*>): Boolean {
        return clazz.equals(User())
    }

    override fun validate(target: Any, errors: Errors) {
        val user:User = target as User

        try {
            userDetailsService.loadUserByUsername(user.username)
        } catch (e:UsernameNotFoundException){
            return;
        }

        errors.rejectValue("username","", "Человек с таким именем пользователя уже существует")
    }
}