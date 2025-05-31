package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*



@Entity
@Table(name = "bank_card")
class BankCard(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id:Int,

    @Column(name = "card_number", unique = true)
    var cardNumber:String
)