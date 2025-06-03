package ru.kpfu.itis.tomatoevents.service

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.Role
import ru.kpfu.itis.tomatoevents.entity.VipApplication
import ru.kpfu.itis.tomatoevents.repository.VipClientApplicationRepository


@Service
class VipClientApplicationService(
    private val userDetailsService: UserDetailsServiceImpl,
    private val vipClientApplicationRepository: VipClientApplicationRepository
) {

    @Transactional
    fun approveApplication(applicationId: Int) {
//        val application = vipClientApplicationRepository.findById(applicationId)
//            .orElseThrow { RuntimeException("Application not found!") }

        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails
        val username = userDetails.username
        val user = userDetailsService.findByUsername(username)
            .apply {
                role = Role.VIP
            }

        userDetailsService.save(user)
        vipClientApplicationRepository.deleteById(applicationId)
    }

    @Transactional
    fun rejectApplication(applicationId: Int) {
        vipClientApplicationRepository.deleteById(applicationId)
    }

    @Transactional
    fun save(application: VipApplication) {
        vipClientApplicationRepository.save(application)
    }

    fun findAll(): List<VipApplication> = vipClientApplicationRepository.findAll().toList()

    fun findByOwnerId(id: Long): VipApplication? = vipClientApplicationRepository.findByApplicantName_Id(id)
}