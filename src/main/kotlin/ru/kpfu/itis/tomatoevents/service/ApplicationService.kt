package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.Application
import ru.kpfu.itis.tomatoevents.exception.ApplicationNotFoundException
import ru.kpfu.itis.tomatoevents.repository.ApplicationRepository
import ru.kpfu.itis.tomatoevents.repository.EventRepository


@Service
class ApplicationService(
    private val applicationRepository: ApplicationRepository,
    private val eventRepository: EventRepository
) {

    @Transactional
    fun approveApplication(appId:Long){
        val app: Application? = applicationRepository.findById(appId).orElseThrow{
                ApplicationNotFoundException("Application not found!")
            }

        app?.let {
            val event = it.event
            event.apply {
                status = true
            }.run {  eventRepository.save(this) }
        }
        applicationRepository.deleteById(appId)
    }
    @Transactional
    fun rejectApplication(appId:Long){
        val app: Application? = applicationRepository.findById(appId).orElseThrow{
            ApplicationNotFoundException("Application not found!")
        }
        app?.let {
            val event = app.event
            event.apply {
                status = false
            }.run {  eventRepository.save(this) }
        }

        applicationRepository.deleteById(appId)
    }

    fun findAll():List<Application> = applicationRepository.findAll()

    @Transactional
    fun save(app:Application){
        applicationRepository.save(app)
    }
}