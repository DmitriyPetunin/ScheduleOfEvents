package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.VipApplication


@Repository
interface VipClientApplicationRepository:CrudRepository<VipApplication,Int> {

    fun findByApplicantName_Id(id:Long):VipApplication
}