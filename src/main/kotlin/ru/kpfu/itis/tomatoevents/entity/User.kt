package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import lombok.Data
import lombok.NoArgsConstructor
import java.util.*

@Entity
@Table(name = "users")
class User(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long = 0,

    @NotEmpty
    @Column(name = "username", unique = true)
    var userName: String? = "",

    @Column(name = "avatarFileName")
    var avatarFileName: String? = null,

    @Column(name = "firstName")
    var firstName: String? = "",

    @Column(name = "lastName")
    var lastName: String? = "",

    @Column(name = "surName")
    var surName: String? = null,

    @Column(name = "password")
    var password: String = "",

    @Email
    @Column(name = "email", unique = true)
    var email: String? = null,

    @Column(name = "phone_number")
    var phoneNumber: String? = null,

    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    var role: Role = Role.USER,

    @Min(value = 0)
    @Column(name = "age")
    var age: Int = 0,

    @OneToMany(mappedBy = "owner", cascade = [CascadeType.ALL], orphanRemoval = true)
    var events: MutableList<Event> = mutableListOf(),

    @OneToMany(mappedBy = "ownerTicket", cascade = [CascadeType.ALL], orphanRemoval = true)
    var tickets: MutableList<Ticket> = mutableListOf(),
)