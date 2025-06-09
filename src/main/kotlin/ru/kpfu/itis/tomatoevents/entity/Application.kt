package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*


@Entity
data class Application(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id:Long = 0,

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    var applicant:User,

    @Column(name = "is_approved")
    var isApproved:Boolean = false,

    @OneToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id", nullable = false)
    var event:Event
)