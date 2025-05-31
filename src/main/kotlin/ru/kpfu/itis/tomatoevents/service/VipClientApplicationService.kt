package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.repository.VipClientApplicationRepository


@Service
class VipClientApplicationService(
    private val userDetailsServiceImpl: UserDetailsServiceImpl,
    private val vipClientApplicationRepository: VipClientApplicationRepository
) {
    @Transactional
    fun approveApplication(appId:Int){

    }

    fun findByOwnerId(id:Long) = vipClientApplicationRepository.findByApplicantName_Id(id)
}