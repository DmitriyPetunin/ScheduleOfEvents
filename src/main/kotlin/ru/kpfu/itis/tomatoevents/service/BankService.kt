package ru.kpfu.itis.tomatoevents.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.BankCard
import ru.kpfu.itis.tomatoevents.repository.BankRepository

@Service
@Transactional(readOnly = true)
class BankService(
    private val bankRepository: BankRepository
) {

    fun findByCardNumber(cardNumber: String) = bankRepository.findBankCardByCardNumber(cardNumber)

    @Transactional
    fun pay(cardNum: String, price: Int) {
        val bankCard = findByCardNumber(cardNum)
        bankCard.balance = bankCard.balance.minus(price)
    }

    fun findAll(): List<BankCard> = bankRepository.findAll()

    @Transactional
    fun save(bankCard: BankCard) = bankRepository.save(bankCard)

    fun findExpensiveCards(minBalance: Int): List<BankCard> {
        return bankRepository.findByBalanceGreaterThan(minBalance)
    }
}