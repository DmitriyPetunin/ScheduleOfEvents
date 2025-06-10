package ru.kpfu.itis.tomatoevents.repository

import jakarta.persistence.criteria.CriteriaBuilder.In
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.Price
@Repository
interface PriceRepository: JpaRepository<Price, Long> {
}