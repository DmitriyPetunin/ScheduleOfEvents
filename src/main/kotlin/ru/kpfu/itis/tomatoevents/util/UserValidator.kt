package ru.kpfu.itis.tomatoevents.util

import lombok.RequiredArgsConstructor
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Component
import org.springframework.validation.Errors
import org.springframework.validation.Validator
import ru.kpfu.itis.tomatoevents.dto.UserRegistrationDto
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl


@Component
class UserValidator(
    private val userDetailsService: UserDetailsServiceImpl
):Validator {


    override fun supports(clazz: Class<*>): Boolean {
        return UserRegistrationDto::class.java.isAssignableFrom(clazz)
    }

    override fun validate(target: Any, errors: Errors) {
        val user:UserRegistrationDto = target as UserRegistrationDto

        try {
            userDetailsService.loadUserByUsername(user.userName)
            errors.rejectValue(
                "userName",  // должно точно соответствовать имени поля в DTO
                "username.duplicate",
                "Пользователь с таким именем уже существует"
            )
        } catch (e:UsernameNotFoundException){
            return;
        } catch (e: Exception) {
            errors.rejectValue(
                "userName",
                "username.validation.error",
                "Произошла ошибка при проверке имени пользователя"
            )
        }

        errors.rejectValue("username","", "Человек с таким именем пользователя уже существует")
    }
}