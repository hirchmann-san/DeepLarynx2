package com.example.demo.config

import com.example.demo.model.Building
import com.example.demo.model.Floor
import com.example.demo.model.Room
import com.example.demo.repository.BuildingRepository
import com.example.demo.repository.FloorRepository
import com.example.demo.repository.RoomRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DataInitializer {
    @Bean
    fun initializeData(
        buildingRepository: BuildingRepository,
        floorRepository: FloorRepository,
        roomRepository: RoomRepository
    ): CommandLineRunner {
        return CommandLineRunner {
            fillMissingRoomReservationLimits(roomRepository)

            if (buildingRepository.count() == 0L) {
                val buildingA = buildingRepository.save(
                    Building(name = "Building A", address = "Kilinskiego 98")
                )
                val buildingB = buildingRepository.save(
                    Building(name = "Building B", address = "Sienkiewicza 9")
                )
                val buildingC = buildingRepository.save(
                    Building(name = "Building C", address = "Pomorska 83")
                )

                val floorsA = createFloors(buildingA, floorRepository)
                val floorsB = createFloors(buildingB, floorRepository)
                val floorsC = createFloors(buildingC, floorRepository)

                roomRepository.saveAll(
                    listOf(
                        Room(name = "A101", capacity = 30, equipment = "Projector", maxReservationHours = 4, floor = floorsA.getValue(1)),
                        Room(name = "A102", capacity = 25, equipment = "Whiteboard", maxReservationHours = 4, floor = floorsA.getValue(1)),
                        Room(name = "A201", capacity = 40, equipment = "Projector, whiteboard", maxReservationHours = 4, floor = floorsA.getValue(2)),
                        Room(name = "B101", capacity = 30, equipment = "Projector", maxReservationHours = 4, floor = floorsB.getValue(1)),
                        Room(name = "B102", capacity = 25, equipment = "Whiteboard", maxReservationHours = 4, floor = floorsB.getValue(1)),
                        Room(name = "B201", capacity = 40, equipment = "Projector, whiteboard", maxReservationHours = 4, floor = floorsB.getValue(2)),
                        Room(name = "C101", capacity = 30, equipment = "Projector", maxReservationHours = 4, floor = floorsC.getValue(1)),
                        Room(name = "C102", capacity = 25, equipment = "Whiteboard", maxReservationHours = 4, floor = floorsC.getValue(1)),
                        Room(name = "C201", capacity = 40, equipment = "Projector, whiteboard", maxReservationHours = 4, floor = floorsC.getValue(2))
                    )
                )
            }
        }
    }

    private fun fillMissingRoomReservationLimits(roomRepository: RoomRepository) {
        roomRepository.findAll()
            .filter { room -> room.maxReservationHours == null }
            .forEach { room ->
                room.maxReservationHours = 4
                roomRepository.save(room)
            }
    }

    private fun createFloors(
        building: Building,
        floorRepository: FloorRepository
    ): Map<Int, Floor> {
        return listOf(0, 1, 2).associateWith { number ->
            floorRepository.save(Floor(number = number, building = building))
        }
    }
}
