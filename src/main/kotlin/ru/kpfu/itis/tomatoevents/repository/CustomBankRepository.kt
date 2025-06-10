package ru.kpfu.itis.tomatoevents.repository

import ru.kpfu.itis.tomatoevents.entity.BankCard

interface CustomBankRepository {
    fun findByBalanceGreaterThan(minBalance: Int): List<BankCard>
    fun findByPartialCardNumber(numberPart: String): List<BankCard>
}