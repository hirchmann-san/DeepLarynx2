package com.example.demo.service

import com.example.demo.dto.ClojureExistingReservation
import com.example.demo.dto.ClojureReservationValidationRequest
import com.example.demo.dto.ClojureReservationValidationResponse
import com.example.demo.dto.ReservationCreateRequest
import com.example.demo.dto.ReservationResponse
import com.example.demo.exception.BadRequestException
import com.example.demo.exception.ConflictException
import com.example.demo.exception.NotFoundException
import com.example.demo.mapper.toResponse
import com.example.demo.model.Reservation
import com.example.demo.repository.ReservationRepository
import com.example.demo.repository.RoomRepository
import org.springframework.stereotype.Service
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

@Service
class ReservationService(
    private val reservationRepository: ReservationRepository,
    private val roomRepository: RoomRepository,
    private val clojureValidationClient: ClojureValidationClient,
    private val notificationService: NotificationService
) {
    fun getAll(): List<ReservationResponse> {
        return reservationRepository.findAll().map { it.toResponse() }
    }

    fun getWeekByBuildingId(buildingId: Long): List<ReservationResponse> {
        val weekStart = LocalDate.now()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atStartOfDay()
        val weekEnd = weekStart.plusWeeks(1)

        return reservationRepository.findByRoomFloorBuildingId(buildingId)
            .filter { reservation ->
                reservation.status == "ACTIVE" &&
                    reservation.startTime.isBefore(weekEnd) &&
                    reservation.endTime.isAfter(weekStart)
            }
            .map { it.toResponse() }
    }

    fun create(request: ReservationCreateRequest): ReservationResponse {
        val room = roomRepository.findById(request.roomId)
            .orElseThrow { NotFoundException("Room does not exist") }
        val maxReservationHours = room.maxReservationHours ?: 4

        val existingReservations = reservationRepository.findByRoomId(request.roomId)
        val clojureRequest = ClojureReservationValidationRequest(
            roomId = request.roomId,
            roomStatus = room.status,
            maxReservationHours = maxReservationHours,
            startTime = request.startTime,
            endTime = request.endTime,
            existingReservations = existingReservations
                .filter { it.status == "ACTIVE" }
                .map {
                    ClojureExistingReservation(
                        startTime = it.startTime,
                        endTime = it.endTime,
                        status = it.status
                    )
                }
        )

        val clojureResponse = clojureValidationClient.validate(clojureRequest)
        rejectIfClojureValidationFailed(clojureResponse)

        if (request.startTime.isAfter(request.endTime)) {
            throw BadRequestException("Start time cannot be after end time")
        }

        if (request.startTime.isEqual(request.endTime)) {
            throw BadRequestException("Start time cannot be equal to end time")
        }

        val duration = Duration.between(request.startTime, request.endTime)
        if (duration > Duration.ofHours(maxReservationHours.toLong())) {
            throw BadRequestException("Reservation cannot be longer than $maxReservationHours hours")
        }

        val hasOverlap = reservationRepository.existsActiveReservationOverlap(
            roomId = request.roomId,
            startTime = request.startTime,
            endTime = request.endTime
        )
        if (hasOverlap) {
            throw ConflictException("Room already reserved in this time range")
        }

        val reservation = Reservation(
            room = room,
            userName = request.userName,
            startTime = request.startTime,
            endTime = request.endTime,
            status = "ACTIVE"
        )

        val savedReservation = reservationRepository.save(reservation)
        notificationService.sendReservationConfirmation(savedReservation)

        return savedReservation.toResponse()
    }

    private fun rejectIfClojureValidationFailed(response: ClojureReservationValidationResponse) {
        if (response.valid) {
            return
        }

        val reason = response.reason ?: "Reservation is invalid"
        when {
            reason == "Start time must be before end time" -> throw BadRequestException(reason)
            reason.startsWith("Reservation duration cannot exceed") -> throw BadRequestException(reason)
            reason == "Room is not available" -> throw ConflictException(reason)
            reason == "Room already reserved in this time range" -> throw ConflictException(reason)
            else -> throw BadRequestException(reason)
        }
    }

    fun cancel(id: Long) {
        val reservation = reservationRepository.findById(id)
            .orElseThrow { NotFoundException("Reservation does not exist") }

        reservation.status = "CANCELLED"
        val savedReservation = reservationRepository.save(reservation)
        notificationService.sendReservationCancellation(savedReservation)
    }

    fun cancelActiveFuture(id: Long): ReservationResponse {
        val reservation = reservationRepository.findById(id)
            .orElseThrow { NotFoundException("Reservation does not exist") }

        if (reservation.status != "ACTIVE") {
            throw BadRequestException("Only ACTIVE reservations can be cancelled")
        }

        if (!reservation.startTime.isAfter(LocalDateTime.now())) {
            throw BadRequestException("Reservation cannot be cancelled after it has started")
        }

        reservation.status = "CANCELLED"
        val savedReservation = reservationRepository.save(reservation)
        notificationService.sendReservationCancellation(savedReservation)

        return savedReservation.toResponse()
    }
}
