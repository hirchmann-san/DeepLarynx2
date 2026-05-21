package com.example.demo.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.time.LocalDateTime

data class BuildingCreateRequest(
    @Schema(example = "Building A")
    @field:NotBlank(message = "Building name is required")
    val name: String,

    @Schema(example = "Kilinskiego 98")
    val address: String? = null,

    @Schema(example = "Main university building")
    val description: String? = null
)

data class FloorCreateRequest(
    @Schema(example = "1")
    val number: Int,

    @Schema(example = "1")
    @field:Positive(message = "Building id must be positive")
    val buildingId: Long
)

data class RoomCreateRequest(
    @Schema(example = "A101")
    @field:NotBlank(message = "Room name is required")
    val name: String,

    @Schema(example = "30")
    @field:Positive(message = "Capacity must be positive")
    val capacity: Int,

    @Schema(example = "Projector, whiteboard")
    val equipment: String? = null,

    @Schema(example = "AVAILABLE")
    val status: String? = null,

    @Schema(example = "4")
    @field:Positive(message = "Max reservation hours must be positive")
    val maxReservationHours: Int? = null,

    @Schema(example = "1")
    @field:Positive(message = "Floor id must be positive")
    val floorId: Long
)

data class RoomUpdateRequest(
    @Schema(example = "A101")
    @field:NotBlank(message = "Room name is required")
    val name: String,

    @Schema(example = "30")
    @field:Positive(message = "Capacity must be positive")
    val capacity: Int,

    @Schema(example = "Projector, whiteboard")
    val equipment: String? = null,

    @Schema(example = "AVAILABLE")
    @field:NotBlank(message = "Room status is required")
    val status: String,

    @Schema(example = "4")
    @field:Positive(message = "Max reservation hours must be positive")
    val maxReservationHours: Int,

    @Schema(example = "1")
    @field:Positive(message = "Floor id must be positive")
    val floorId: Long
)

data class RoomStatusUpdateRequest(
    @Schema(example = "MAINTENANCE")
    @field:NotBlank(message = "Room status is required")
    val status: String
)

data class UpdateRoleRequest(
    @Schema(example = "TEACHER")
    @field:NotBlank(message = "Role is required")
    val role: String
)

data class ReservationCreateRequest(
    @Schema(example = "1")
    @field:Positive(message = "Room id must be positive")
    val roomId: Long,

    @Schema(example = "Anna Kowalska")
    @field:NotBlank(message = "User name is required")
    val userName: String,

    @Schema(example = "2026-05-13T12:00:00")
    @field:NotNull(message = "Start time is required")
    val startTime: LocalDateTime,

    @Schema(example = "2026-05-13T14:00:00")
    @field:NotNull(message = "End time is required")
    val endTime: LocalDateTime
)
