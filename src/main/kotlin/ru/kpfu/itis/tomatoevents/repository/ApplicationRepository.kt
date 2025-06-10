package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.domain.Page
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.Application
import java.awt.print.Pageable



@Repository
interface ApplicationRepository: JpaRepository<Application, Long> {

    @Query("""
        SELECT a FROM Application a 
        WHERE a.isApproved = :isApproved 
        AND a.applicant.id = :userId
    """)
    fun findByApprovalStatusAndUserId(
        @Param("isApproved") isApproved: Boolean,
        @Param("userId") userId: Long
    ): List<Application>

    @Query("""
    SELECT a FROM Application a 
    WHERE a.event.id = :eventId 
    ORDER BY a.id DESC
""")
    fun findByEventIdWithPagination(
        @Param("eventId") eventId: Long,
        pageable: org.springframework.data.domain.Pageable
    ): Page<Application>

}