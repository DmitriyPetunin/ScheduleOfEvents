package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import ru.kpfu.itis.tomatoevents.util.DatabaseTables

@Entity
@Table(name = DatabaseTables.USERS)
data class User(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long = 0,

    @NotEmpty(message = "Имя пользователя не может быть пустым")
    @Column(name = "username", unique = true, nullable = false)
    var userName: String,

    @Email
    @Column(name = "email", unique = true, nullable = false)
    var email: String,

    @Column(name = "password", nullable = false)
    var password: String,

    @Column(name = "firstName")
    var firstName: String? = null,

    @Column(name = "lastName")
    var lastName: String? = null,

    @Column(name = "avatarFileName")
    var avatarFileName: String? = null,

    @Column(name = "phone_number")
    var phoneNumber: String? = null,

    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    var role: Role = Role.USER,

    @Min(value = 0)
    @Column(name = "age")
    var age: Int? = null,

    @OneToMany(mappedBy = "owner", cascade = [CascadeType.ALL], orphanRemoval = true)
    val events: MutableList<Event> = mutableListOf(),

    @OneToMany(mappedBy = "ownerTicket", cascade = [CascadeType.ALL], orphanRemoval = true)
    val tickets: MutableList<Ticket> = mutableListOf(),
){
    companion object{
        val EMPTY = User(
            id = 0,
            userName = "",
            email = "",
            password = "",

        )
    }
}