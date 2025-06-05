package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*



@Entity
@Table(name = "bank_card")
class BankCard(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Int = 0,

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
) {

    override fun toString(): String {
        return "BankCard(cardNumber='$cardNumber', cvc='$cvc', duration='$duration', balance=$balance)"
    }
}