package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.kpfu.itis.tomatoevents.entity.User
import java.util.Optional

interface UserRepository: JpaRepository<User,Long>{

    fun findByUsername(name:String):Optional<User>

    fun findUserById(id:Long): Optional<User>
}