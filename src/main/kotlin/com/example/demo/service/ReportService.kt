package com.example.demo.service

import com.example.demo.dto.ReservationStatsResponse
import com.example.demo.repository.ReservationRepository
import org.springframework.stereotype.Service

@Service
class ReportService(
    private val reservationRepository: ReservationRepository
) {
    fun getReservationStats(): ReservationStatsResponse {
        val reservations = reservationRepository.findAll()

        val totalReservations = reservations.size.toLong()
        val activeReservations = reservations.count { it.status == "ACTIVE" }.toLong()
        val cancelledReservations = reservations.count { it.status == "CANCELLED" }.toLong()
        val mostReservedRoom = reservations
            .groupingBy { it.room.name }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
        val reservationsPerBuilding = reservations
            .groupingBy { it.room.floor.building.name }
            .eachCount()
            .mapValues { it.value.toLong() }

        return ReservationStatsResponse(
            totalReservations = totalReservations,
            activeReservations = activeReservations,
            cancelledReservations = cancelledReservations,
            mostReservedRoom = mostReservedRoom,
            reservationsPerBuilding = reservationsPerBuilding
        )
    }

    fun exportReservationsCsv(): String {
        val header = "id,roomName,buildingName,userName,startTime,endTime,status"
        val rows = reservationRepository.findAll().map { reservation ->
            listOf(
                reservation.id?.toString() ?: "",
                reservation.room.name,
                reservation.room.floor.building.name,
                reservation.userName,
                reservation.startTime.toString(),
                reservation.endTime.toString(),
                reservation.status
            ).joinToString(",") { escapeCsv(it) }
        }

        return (listOf(header) + rows).joinToString("\n")
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n")
        val escapedValue = value.replace("\"", "\"\"")

        return if (needsQuotes) {
            "\"$escapedValue\""
        } else {
            escapedValue
        }
    }
}
