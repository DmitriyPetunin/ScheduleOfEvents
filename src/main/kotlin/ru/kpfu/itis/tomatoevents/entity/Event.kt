package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*


@Entity
@Table(name = "event")
data class Event (

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id:Long,

    @Column(name = "status")
    val status:Boolean,

    @Column(name = "status")
    val name:String
)