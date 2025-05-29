package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.Hall


@Repository
interface HallRepository:CrudRepository<Hall,Int> {

    override fun findAll():List<Hall>
}