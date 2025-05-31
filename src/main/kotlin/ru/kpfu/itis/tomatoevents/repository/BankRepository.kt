package ru.kpfu.itis.tomatoevents.repository

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import ru.kpfu.itis.tomatoevents.entity.BankCard


@Repository
interface BankRepository: CrudRepository<BankCard,Int> {

    fun findBankCardByCardNumber(number:String):BankCard
}