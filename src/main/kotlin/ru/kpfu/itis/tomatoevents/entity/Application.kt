package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*


@Entity
class Application(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id:Int,

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    var applicantName:User,

    @Column(name = "is_approved")
    var isApproved:Boolean,

    @OneToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id")
    var event:Event
)