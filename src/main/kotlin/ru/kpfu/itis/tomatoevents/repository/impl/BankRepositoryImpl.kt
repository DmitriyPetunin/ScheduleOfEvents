package ru.kpfu.itis.tomatoevents.repository.impl

import jakarta.persistence.EntityManager
import ru.kpfu.itis.tomatoevents.entity.BankCard
import ru.kpfu.itis.tomatoevents.repository.CustomBankRepository

class BankRepositoryImpl(
    private val entityManager: EntityManager
): CustomBankRepository {


    override fun findByBalanceGreaterThan(minBalance: Int): List<BankCard> {
        val cb = entityManager.criteriaBuilder
        val query = cb.createQuery(BankCard::class.java)
        val root = query.from(BankCard::class.java)

        query.select(root)
            .where(cb.greaterThan(root.get("balance"), minBalance))

        return entityManager.createQuery(query).resultList
    }

    override fun findByPartialCardNumber(numberPart: String): List<BankCard> {
        val cb = entityManager.criteriaBuilder
        val query = cb.createQuery(BankCard::class.java)
        val root = query.from(BankCard::class.java)

        query.select(root)
            .where(cb.like(root.get("cardNumber"), "%$numberPart%"))

        return entityManager.createQuery(query).resultList
    }
}