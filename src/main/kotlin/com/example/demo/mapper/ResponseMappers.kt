package com.example.demo.mapper

import com.example.demo.dto.BuildingResponse
import com.example.demo.dto.FloorResponse
import com.example.demo.dto.NotificationResponse
import com.example.demo.dto.ReservationResponse
import com.example.demo.dto.RoomResponse
import com.example.demo.model.Building
import com.example.demo.model.Floor
import com.example.demo.model.Notification
import com.example.demo.model.Reservation
import com.example.demo.model.Room

fun Building.toResponse(): BuildingResponse {
    return BuildingResponse(
        id = id,
        name = name,
        address = address,
        description = description
    )
}

fun Floor.toResponse(): FloorResponse {
    return FloorResponse(
        id = id,
        number = number,
        buildingId = building.id,
        buildingName = building.name
    )
}

fun Room.toResponse(): RoomResponse {
    return RoomResponse(
        id = id,
        name = name,
        capacity = capacity,
        equipment = equipment,
        status = status,
        maxReservationHours = maxReservationHours ?: 4,
        floorId = floor.id,
        floorNumber = floor.number,
        buildingId = floor.building.id,
        buildingName = floor.building.name
    )
}

fun Reservation.toResponse(): ReservationResponse {
    return ReservationResponse(
        id = id,
        roomId = room.id,
        roomName = room.name,
        buildingName = room.floor.building.name,
        floorNumber = room.floor.number,
        userName = userName,
        startTime = startTime,
        endTime = endTime,
        status = status
    )
}

fun Notification.toResponse(): NotificationResponse {
    return NotificationResponse(
        id = id,
        userName = userName,
        message = message,
        createdAt = createdAt
    )
}
