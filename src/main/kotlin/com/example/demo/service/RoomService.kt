package com.example.demo.service

import com.example.demo.dto.RoomResponse
import com.example.demo.dto.RoomCreateRequest
import com.example.demo.dto.RoomStatusUpdateRequest
import com.example.demo.dto.RoomUpdateRequest
import com.example.demo.exception.BadRequestException
import com.example.demo.exception.NotFoundException
import com.example.demo.mapper.toResponse
import com.example.demo.model.Room
import com.example.demo.repository.FloorRepository
import com.example.demo.repository.ReservationRepository
import com.example.demo.repository.RoomRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class RoomService(
    private val roomRepository: RoomRepository,
    private val floorRepository: FloorRepository,
    private val reservationRepository: ReservationRepository
) {
    private val allowedStatuses = setOf("AVAILABLE", "OCCUPIED", "MAINTENANCE")

    fun getAll(): List<RoomResponse> {
        return roomRepository.findAll().map { it.toResponse() }
    }

    fun getByFloorId(floorId: Long): List<RoomResponse> {
        return roomRepository.findByFloorId(floorId).map { it.toResponse() }
    }

    fun getById(id: Long): RoomResponse {
        return roomRepository.findById(id)
            .orElseThrow { NotFoundException("Room does not exist") }
            .toResponse()
    }

    fun create(request: RoomCreateRequest): RoomResponse {
        val floor = floorRepository.findById(request.floorId)
            .orElseThrow { NotFoundException("Floor does not exist") }
        val status = request.status ?: "AVAILABLE"

        validateRoomStatus(status)

        val room = Room(
            name = request.name,
            capacity = request.capacity,
            equipment = request.equipment,
            status = status,
            maxReservationHours = request.maxReservationHours ?: 4,
            floor = floor
        )

        return roomRepository.save(room).toResponse()
    }

    fun update(id: Long, request: RoomUpdateRequest): RoomResponse {
        val room = roomRepository.findById(id)
            .orElseThrow { NotFoundException("Room does not exist") }
        val floor = floorRepository.findById(request.floorId)
            .orElseThrow { NotFoundException("Floor does not exist") }

        validateRoomStatus(request.status)

        room.name = request.name
        room.capacity = request.capacity
        room.equipment = request.equipment
        room.status = request.status
        room.maxReservationHours = request.maxReservationHours
        room.floor = floor

        return roomRepository.save(room).toResponse()
    }

    fun updateStatus(id: Long, request: RoomStatusUpdateRequest): RoomResponse {
        val room = roomRepository.findById(id)
            .orElseThrow { NotFoundException("Room does not exist") }

        validateRoomStatus(request.status)
        room.status = request.status

        return roomRepository.save(room).toResponse()
    }

    fun search(
        buildingId: Long?,
        floorId: Long?,
        minCapacity: Int?,
        equipment: String?,
        status: String?,
        startTime: LocalDateTime?,
        endTime: LocalDateTime?
    ): List<RoomResponse> {
        if ((startTime == null) != (endTime == null)) {
            throw BadRequestException("Start time and end time must be provided together")
        }

        if (minCapacity != null && minCapacity < 1) {
            throw BadRequestException("Minimum capacity must be positive")
        }

        val equipmentFilter = equipment?.trim()?.takeIf { it.isNotBlank() }
        val statusFilter = status?.trim()?.takeIf { it.isNotBlank() }

        if (statusFilter != null) {
            validateRoomStatus(statusFilter)
        }

        if (startTime != null && endTime != null && !startTime.isBefore(endTime)) {
            throw BadRequestException("Start time must be before end time")
        }

        return roomRepository.findAll()
            .filter { room -> buildingId == null || room.floor.building.id == buildingId }
            .filter { room -> floorId == null || room.floor.id == floorId }
            .filter { room -> minCapacity == null || room.capacity >= minCapacity }
            .filter { room ->
                equipmentFilter == null ||
                    room.equipment?.contains(equipmentFilter, ignoreCase = true) == true
            }
            .filter { room -> statusFilter == null || room.status == statusFilter }
            .filter { room ->
                startTime == null || endTime == null ||
                    !reservationRepository.existsActiveReservationOverlap(
                        roomId = room.id ?: 0L,
                        startTime = startTime,
                        endTime = endTime
                    )
            }
            .map { it.toResponse() }
    }

    private fun validateRoomStatus(status: String) {
        if (status !in allowedStatuses) {
            throw BadRequestException("Room status must be AVAILABLE, OCCUPIED, or MAINTENANCE")
        }
    }
}
