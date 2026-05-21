package com.example.demo.controller

import com.example.demo.dto.NotificationResponse
import com.example.demo.service.NotificationService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/notifications")
class NotificationController(
    private val notificationService: NotificationService
) {
    @Operation(summary = "Get notifications")
    @GetMapping
    fun getNotifications(
        @RequestParam(required = false) userName: String?
    ): List<NotificationResponse> {
        return notificationService.getNotifications(userName)
    }
}
