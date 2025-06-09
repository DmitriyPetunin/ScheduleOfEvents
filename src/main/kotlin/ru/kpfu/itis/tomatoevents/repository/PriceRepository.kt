package ru.kpfu.itis.tomatoevents.repository

import jakarta.persistence.criteria.CriteriaBuilder.In
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import ru.kpfu.itis.tomatoevents.entity.Price

interface PriceRepository: JpaRepository<Price, Long> {
    @Query("SELECT p FROM Price p WHERE p.id IN :ids")
    fun findAllByIds(@Param("ids") ids: List<Int>): List<Price>
}