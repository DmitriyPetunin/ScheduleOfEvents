package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import lombok.NoArgsConstructor
import ru.kpfu.itis.tomatoevents.util.DatabaseTables
import java.time.LocalDate
import java.util.Date


@Entity
@Table(name = DatabaseTables.EVENT)
data class Event(

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "name")
    var name: String,


    @Column(name = "date")
    var date: Date,

    @Column(name = "duration")
    var duration: Long = 0,

    @Column(name = "description", nullable = false)
    var description: String,

    @Column(name = "category")
    var category: String,

    @Column(name = "age")
    var age: String = "",

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    var owner: User,

    @ManyToOne(optional = false)
    @JoinColumn(name = "hall_id", referencedColumnName = "id")
    var hall: Hall,

    @Column(name = "status")
    var status: Boolean = false,

    @OneToMany(mappedBy = "event",cascade = [CascadeType.ALL], orphanRemoval = true)
    var tickets: MutableList<Ticket> = mutableListOf(),

    @OneToMany(mappedBy = "ownerEvent",cascade = [CascadeType.ALL], orphanRemoval = true)
    var prices: MutableList<Price> = mutableListOf(),
){
    companion object{
        val EMPTY = Event(
            id = 0,
            name = "",
            date = Date(),
            duration = 0,
            description = "",
            category = "",
            age = "",
            owner = User.EMPTY,
            hall = Hall.EMPTY,
        )
    }
}