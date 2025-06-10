package ru.kpfu.itis.tomatoevents.entity


import jakarta.persistence.*
import ru.kpfu.itis.tomatoevents.util.DatabaseTables
import kotlin.math.E

@Entity
@Table(name = DatabaseTables.PRICE)
class Price(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long = 0,

    @Column(name = "price")
    var price: Int,

    @ManyToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id")
    var ownerEvent: Event,

    @OneToMany(mappedBy = "price", cascade = [CascadeType.ALL], orphanRemoval = true)
    var tickets: MutableList<Ticket> = mutableListOf(),
){
    companion object{
        val EMPTY = Price(
            id = 0,
            price = 100,
            ownerEvent = Event.EMPTY,
            tickets = mutableListOf()
        )
    }
}