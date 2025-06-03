package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.Application
import java.util.*


@Repository
interface ApplicationRepository:CrudRepository<Application,Int>{

}