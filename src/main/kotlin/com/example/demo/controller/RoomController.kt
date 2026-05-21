package com.example.demo.controller

import com.example.demo.dto.RoomCreateRequest
import com.example.demo.dto.RoomResponse
import com.example.demo.dto.RoomStatusUpdateRequest
import com.example.demo.dto.RoomUpdateRequest
import com.example.demo.service.RoomService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/rooms")
class RoomController(
    private val roomService: RoomService
) {
    @Operation(summary = "Get all rooms or rooms by floor")
    @GetMapping
    fun getRooms(@RequestParam(required = false) floorId: Long?): List<RoomResponse> {
        return if (floorId == null) {
            roomService.getAll()
        } else {
            roomService.getByFloorId(floorId)
        }
    }

    @Operation(summary = "Search rooms with filters")
    @GetMapping("/search")
    fun searchRooms(
        @RequestParam(required = false) buildingId: Long?,
        @RequestParam(required = false) floorId: Long?,
        @RequestParam(required = false) minCapacity: Int?,
        @RequestParam(required = false) equipment: String?,
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        startTime: LocalDateTime?,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        endTime: LocalDateTime?
    ): List<RoomResponse> {
        return roomService.search(
            buildingId = buildingId,
            floorId = floorId,
            minCapacity = minCapacity,
            equipment = equipment,
            status = status,
            startTime = startTime,
            endTime = endTime
        )
    }

    @Operation(summary = "Get room by id")
    @GetMapping("/{id}")
    fun getRoom(@PathVariable id: Long): RoomResponse {
        return roomService.getById(id)
    }

    @Operation(summary = "Create a room")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createRoom(@Valid @RequestBody request: RoomCreateRequest): RoomResponse {
        return roomService.create(request)
    }

    @Operation(summary = "Update room details")
    @PutMapping("/{id}")
    fun updateRoom(
        @PathVariable id: Long,
        @Valid @RequestBody request: RoomUpdateRequest
    ): RoomResponse {
        return roomService.update(id, request)
    }

    @Operation(summary = "Update room status")
    @PatchMapping("/{id}/status")
    fun updateRoomStatus(
        @PathVariable id: Long,
        @Valid @RequestBody request: RoomStatusUpdateRequest
    ): RoomResponse {
        return roomService.updateStatus(id, request)
    }
}
