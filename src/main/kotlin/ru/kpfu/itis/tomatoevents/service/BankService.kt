package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.BankCard
import ru.kpfu.itis.tomatoevents.repository.BankRepository


@Service
class BankService(
    private val bankRepository: BankRepository
) {

    fun findByCardNumber(number:String) = bankRepository.findBankCardByCardNumber(number = number)



    fun findAll():List<BankCard>{
        return bankRepository.findAll().toList()
    }

    @Transactional
    fun save(bankCard: BankCard) = bankRepository.save(bankCard)
}