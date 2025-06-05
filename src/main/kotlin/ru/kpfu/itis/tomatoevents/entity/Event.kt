package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import lombok.NoArgsConstructor
import java.util.Date


@Entity
@Table(name = "Event")
class Event(

    @Column(name = "status")
    var status: Boolean = false,

    @Column(name = "name")
    var name: String = "",

    @Column(name = "date")
    var date: Date = Date(),

    @Column(name = "duration")
    var duration: Long = 0,

    @Column(name = "description")
    var description: String = "",

    @Column(name = "category")
    var category: String = "",

    @Column(name = "age")
    var age: String = "",

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    var owner: User,

    @OneToMany(mappedBy = "event")
    var tickets: MutableList<Ticket> = mutableListOf(),

    @OneToMany(mappedBy = "ownerEvent")
    var prices: MutableList<Price> = mutableListOf(),

    @ManyToOne
    @JoinColumn(name = "hall_id", referencedColumnName = "id")
    var hall: Hall = Hall(),
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
)