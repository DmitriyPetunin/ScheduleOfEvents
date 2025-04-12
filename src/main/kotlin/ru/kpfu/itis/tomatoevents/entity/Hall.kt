package ru.kpfu.itis.tomatoevents.entity



import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "Hall")
data class Hall(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Int = 0,

    @Column(name = "name")
    var name: String? = null,

    @Column(name = "count_seats")
    var countSeats: Int? = null,

    @OneToMany(mappedBy = "hall", cascade = [CascadeType.ALL], orphanRemoval = true)
    var events: MutableList<Event> = mutableListOf()
)