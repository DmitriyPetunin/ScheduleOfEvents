package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.VipApplication


@Repository
interface VipClientApplicationRepository: JpaRepository<VipApplication, Long> {

    fun findByApplicantId(userId: Long): VipApplication
}