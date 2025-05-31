package ru.kpfu.itis.tomatoevents.repository

import jakarta.persistence.criteria.CriteriaBuilder.In
import org.springframework.data.repository.CrudRepository
import ru.kpfu.itis.tomatoevents.entity.Price

interface PriceRepository:CrudRepository<Price,Int> {
}