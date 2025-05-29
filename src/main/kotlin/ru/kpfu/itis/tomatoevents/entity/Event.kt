package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*
import java.util.Date


@Entity
@Table(name = "Event")
class Event (
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id:Long,

    @Column(name = "status")
    var status:Boolean,

    @Column(name = "name")
    var name:String,

    @Column(name = "date")
    var date:Date,

    @Column(name = "duration")
    var duration:Long,

    @Column(name = "description")
    var description:String,

    @Column(name = "category")
    var category:String,

    @Column(name = "age")
    var age:String,

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    var owner:User,

    @OneToMany(mappedBy = "event")
    var tickets:MutableList<Ticket>,


    @ManyToOne
    @JoinColumn(name = "hall_id", referencedColumnName = "id")
    var hall:Hall,

)