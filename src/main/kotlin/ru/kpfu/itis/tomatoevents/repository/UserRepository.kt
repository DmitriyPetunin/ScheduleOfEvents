package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.User
import java.util.Optional

@Repository
interface UserRepository: JpaRepository<User,Long>{
    fun existsByUserName(username: String): Boolean
    fun existsUserById(id:Long):Boolean
    fun findByUserName(name:String): User?
    fun findUserByEmail(email:String): User?
}