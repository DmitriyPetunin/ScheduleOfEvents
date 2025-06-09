package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import ru.kpfu.itis.tomatoevents.util.DatabaseTables


@Entity
@Table(name = DatabaseTables.TICKET)
class Ticket (
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "col")
    var col: String,

    @Column(name = "row")
    var row: String,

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