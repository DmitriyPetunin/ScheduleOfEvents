package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*


@Entity
@Table(name = "ticket")
class Ticket (
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int = 0,

    @Column(name = "col")
    var col: String? = null,

    @Column(name = "row")
    var row: String? = null,

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    var ownerTicket:User,

    @ManyToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id")
    var event: Event,


    @ManyToOne
    @JoinColumn(name = "price_id", referencedColumnName = "id")
    var price:Price,
)