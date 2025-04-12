package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import java.util.*

@Entity
@Table(name = "users")
data class User(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long? = null,

    @NotEmpty
    @Column(name = "username", unique = true)
    var username: String? = null,

    @Column(name = "avatarFileName")
    var avatarFileName: String? = null,

    @Column(name = "name")
    var name: String? = null,

    @Column(name = "familyName")
    var familyName: String? = null,

    @Column(name = "surname")
    var surname: String? = null,

    @Column(name = "password")
    var password: String? = null,

    @Email
    @Column(name = "email", unique = true)
    var email: String? = null,

    @Column(name = "phone_number")
    var phoneNumber: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    var role: Role? = null,

    @Min(value = 0)
    @Column(name = "age")
    var age: Int? = null,

    @OneToMany(mappedBy = "owner", cascade = [CascadeType.ALL], orphanRemoval = true)
    var events: MutableList<Event> = mutableListOf(),

    @OneToMany(mappedBy = "ownerTicket", cascade = [CascadeType.ALL], orphanRemoval = true)
    var tickets: MutableList<Ticket> = mutableListOf()
)