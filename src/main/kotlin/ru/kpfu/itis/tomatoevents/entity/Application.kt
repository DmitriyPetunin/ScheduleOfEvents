package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*


@Entity
class Application(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id:Int = 0,

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    var applicantName:User = User(),

    @Column(name = "is_approved")
    var isApproved:Boolean = false,

    @OneToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id")
    var event:Event = Event()
)