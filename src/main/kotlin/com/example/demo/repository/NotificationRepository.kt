package com.example.demo.repository

import com.example.demo.model.Notification
import org.springframework.data.jpa.repository.JpaRepository

interface NotificationRepository : JpaRepository<Notification, Long> {
    fun findByUserNameOrderByCreatedAtDesc(userName: String): List<Notification>

    fun findAllByOrderByCreatedAtDesc(): List<Notification>
}
