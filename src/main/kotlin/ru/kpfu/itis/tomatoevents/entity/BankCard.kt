package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import ru.kpfu.itis.tomatoevents.util.DatabaseTables


@Entity
@Table(name = DatabaseTables.BANK_CARD)
class BankCard(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long = 0,

    @Column(name = "card_number", unique = true)
    var cardNumber: String = "",

    @Column(name = "owner")
    var owner: String = "",

    @Column(name = "description")
    var description: String = "",

    @Column(name = "cvc")
    var cvc: String = "",

    @Column(name = "duration")
    var duration: String = "",

    @Column(name = "balance")
    var balance: Int = 0
)