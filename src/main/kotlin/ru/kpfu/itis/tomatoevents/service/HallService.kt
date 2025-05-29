package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.Hall
import ru.kpfu.itis.tomatoevents.repository.HallRepository


@Service
class HallService(
    private val hallRepository: HallRepository
) {

    fun findAll():List<Hall> = hallRepository.findAll()

    @Transactional
    fun save(hall:Hall){
        hallRepository.save(hall)
    }
}