package com.example.demo.service

import com.example.demo.dto.NotificationResponse
import com.example.demo.mapper.toResponse
import com.example.demo.model.Notification
import com.example.demo.model.Reservation
import com.example.demo.repository.NotificationRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository
) {
    private val logger = LoggerFactory.getLogger(NotificationService::class.java)

    fun sendReservationConfirmation(reservation: Reservation) {
        val message = "Reservation confirmation email sent to user: ${reservation.userName}"
        logger.info(message)
        saveNotification(reservation.userName, message)
    }

    fun sendReservationCancellation(reservation: Reservation) {
        val message = "Reservation cancellation email sent to user: ${reservation.userName}"
        logger.info(message)
        saveNotification(reservation.userName, message)
    }

    fun getNotifications(userName: String?): List<NotificationResponse> {
        val notifications = if (userName.isNullOrBlank()) {
            notificationRepository.findAllByOrderByCreatedAtDesc()
        } else {
            notificationRepository.findByUserNameOrderByCreatedAtDesc(userName)
        }

        return notifications.map { it.toResponse() }
    }

    private fun saveNotification(userName: String, message: String) {
        notificationRepository.save(
            Notification(
                userName = userName,
                message = message,
                createdAt = LocalDateTime.now()
            )
        )
    }
}
