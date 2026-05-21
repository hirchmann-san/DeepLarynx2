package com.example.demo.service

import com.example.demo.dto.UserResponse
import com.example.demo.exception.BadRequestException
import com.example.demo.exception.NotFoundException
import com.example.demo.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository
) {
    companion object {
        private val VALID_ROLES = setOf("USER", "TEACHER", "ADMIN", "BANNED")
    }

    fun getAll(): List<UserResponse> {
        return userRepository.findAll().map { user ->
            UserResponse(
                id = user.id ?: 0L,
                name = user.name,
                email = user.email,
                role = user.role
            )
        }
    }

    fun updateRole(id: Long, role: String): UserResponse {
        if (role !in VALID_ROLES) {
            throw BadRequestException("Invalid role. Allowed values: ${VALID_ROLES.joinToString()}")
        }

        val user = userRepository.findById(id).orElseThrow {
            NotFoundException("User not found")
        }

        user.role = role
        val saved = userRepository.save(user)

        return UserResponse(
            id = saved.id ?: 0L,
            name = saved.name,
            email = saved.email,
            role = saved.role
        )
    }
}
