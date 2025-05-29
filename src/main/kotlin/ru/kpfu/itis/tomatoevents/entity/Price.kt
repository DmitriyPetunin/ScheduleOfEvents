package ru.kpfu.itis.tomatoevents.entity


import jakarta.persistence.*

@Entity
@Table(name = "Price")
class Price(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Int = 0,

    @Column(name = "price")
    var price: Int? = null,

    @ManyToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id")
    var ownerEvent: Event? = null,

    @OneToMany(mappedBy = "price", cascade = [CascadeType.ALL], orphanRemoval = true)
    var tickets: MutableList<Ticket>,
)