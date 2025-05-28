package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.User
import java.util.Optional

@Repository
interface UserRepository: CrudRepository<User,Long>{

    fun findByUserName(name:String): User?

    fun findUserById(id:Long): User?
}