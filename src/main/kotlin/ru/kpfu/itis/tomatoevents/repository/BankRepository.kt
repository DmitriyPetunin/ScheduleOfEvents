package ru.kpfu.itis.tomatoevents.repository

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.BankCard


@Repository
interface BankRepository: JpaRepository<BankCard, Long>,CustomBankRepository {

    fun findBankCardByCardNumber(number:String):BankCard
}