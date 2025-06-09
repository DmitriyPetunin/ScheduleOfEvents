package ru.kpfu.itis.tomatoevents.entity



import jakarta.persistence.*
import ru.kpfu.itis.tomatoevents.util.DatabaseTables
import java.util.*

@Entity
@Table(name = DatabaseTables.HALL)
class Hall(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long = 0,

    @Column(name = "name")
    val name: String,

    @Column(name = "count_seats")
    var countSeats: Int,

    @OneToMany(mappedBy = "hall", cascade = [CascadeType.ALL], orphanRemoval = true)
    var events: MutableList<Event> = mutableListOf()
){
    companion object{
        val EMPTY = Hall(
            name = "",
            countSeats = 0,
        )
    }
}