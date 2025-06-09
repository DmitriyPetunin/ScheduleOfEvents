package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.Hall
import ru.kpfu.itis.tomatoevents.repository.HallRepository
import ru.kpfu.itis.tomatoevents.exception.HallNotFoundException


@Service
class HallService(
    private val hallRepository: HallRepository
) {

    fun findAll():List<Hall> = hallRepository.findAll()

    fun findById(id:Long):Hall{
        return hallRepository.findById(id).orElseThrow{
            HallNotFoundException(message = "Hall not found with id: $id")
        }
    }

    @Transactional
    fun save(hall:Hall){
        hallRepository.save(hall)
    }
}