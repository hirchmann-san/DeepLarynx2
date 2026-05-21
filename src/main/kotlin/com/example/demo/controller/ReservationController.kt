package com.example.demo.controller

import com.example.demo.dto.ReservationCreateRequest
import com.example.demo.dto.ReservationResponse
import com.example.demo.service.ReservationService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/reservations")
class ReservationController(
    private val reservationService: ReservationService
) {
    @Operation(summary = "Get all reservations")
    @GetMapping
    fun getReservations(): List<ReservationResponse> {
        return reservationService.getAll()
    }

    @Operation(summary = "Get active reservations for the current week by building")
    @GetMapping("/week")
    fun getWeekReservations(@RequestParam buildingId: Long): List<ReservationResponse> {
        return reservationService.getWeekByBuildingId(buildingId)
    }

    @Operation(summary = "Create a reservation")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createReservation(@Valid @RequestBody request: ReservationCreateRequest): ReservationResponse {
        return reservationService.create(request)
    }

    @Operation(summary = "Cancel a reservation")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cancelReservation(@PathVariable id: Long) {
        reservationService.cancel(id)
    }

    @Operation(summary = "Cancel an active future reservation")
    @PatchMapping("/{id}/cancel")
    fun cancelFutureReservation(@PathVariable id: Long): ReservationResponse {
        return reservationService.cancelActiveFuture(id)
    }
}
