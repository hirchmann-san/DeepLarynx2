package com.example.demo.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "rooms")
class Room(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var name: String = "",

    var capacity: Int = 0,

    var equipment: String? = null,

    var status: String = "AVAILABLE",

    var maxReservationHours: Int? = 4,

    @ManyToOne
    @JoinColumn(name = "floor_id")
    var floor: Floor = Floor()
)
