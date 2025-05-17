package ru.kpfu.itis.tomatoevents.entity

import jakarta.persistence.*


@Entity
@Table(name = "ticket")
data class Ticket (
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private var id: Int = 0,

    @Column(name = "col")
    private val col: String? = null,

    @Column(name = "row")
    private var row: String? = null
)