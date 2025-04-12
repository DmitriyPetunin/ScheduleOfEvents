package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.kpfu.itis.tomatoevents.entity.User

interface UserRepository: JpaRepository<User,Long>{

}