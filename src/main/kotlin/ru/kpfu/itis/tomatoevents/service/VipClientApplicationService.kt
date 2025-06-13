package ru.kpfu.itis.tomatoevents.service

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.controller.BaseController
import ru.kpfu.itis.tomatoevents.entity.Role
import ru.kpfu.itis.tomatoevents.entity.VipApplication
import ru.kpfu.itis.tomatoevents.exception.VipApplicationNotFoundException
import ru.kpfu.itis.tomatoevents.repository.VipClientApplicationRepository
import ru.kpfu.itis.tomatoevents.security.UserDetailsImpl


@Service
class VipClientApplicationService(
   private val userService: UserService,
    private val vipClientApplicationRepository: VipClientApplicationRepository
): BaseController(userService = userService) {

    @Transactional
    fun approveApplication(applicationId: Long) {

        val application = vipClientApplicationRepository.findById(applicationId)
            .orElseThrow { throw VipApplicationNotFoundException(message = "vip application doesnt exist with id $applicationId") }
        val user = application.applicant
        user.apply {
            role = Role.VIP
            SecurityContextHolder.getContext().authentication = null
        }
        userService.save(user)
        vipClientApplicationRepository.deleteById(applicationId)
    }

    @Transactional
    fun rejectApplication(applicationId: Long) {
        vipClientApplicationRepository.deleteById(applicationId)
    }

    @Transactional
    fun save(application: VipApplication) {
        vipClientApplicationRepository.save(application)
    }

    fun findAll(): List<VipApplication> = vipClientApplicationRepository.findAll()

    fun findByOwnerId(id: Long): VipApplication{
        return vipClientApplicationRepository.findByApplicantId(id)
    }
}