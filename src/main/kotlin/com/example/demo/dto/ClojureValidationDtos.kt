package com.example.demo.dto

import java.time.LocalDateTime

data class ClojureReservationValidationRequest(
    val roomId: Long,
    val roomStatus: String,
    val maxReservationHours: Int,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val existingReservations: List<ClojureExistingReservation>
)

data class ClojureExistingReservation(
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val status: String
)

data class ClojureReservationValidationResponse(
    val valid: Boolean,
    val reason: String?
)
