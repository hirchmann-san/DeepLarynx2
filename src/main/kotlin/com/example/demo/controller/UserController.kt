package com.example.demo.controller

import com.example.demo.dto.UpdateRoleRequest
import com.example.demo.dto.UserResponse
import com.example.demo.service.UserService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService
) {
    @Operation(summary = "Get all users (admin only)")
    @GetMapping
    fun getUsers(): List<UserResponse> {
        return userService.getAll()
    }

    @Operation(summary = "Update a user role (admin only)")
    @PatchMapping("/{id}/role")
    fun updateUserRole(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateRoleRequest
    ): UserResponse {
        return userService.updateRole(id, request.role)
    }
}
