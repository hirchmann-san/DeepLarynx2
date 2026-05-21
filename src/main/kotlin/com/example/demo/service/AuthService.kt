package com.example.demo.service

import com.example.demo.dto.AuthResponse
import com.example.demo.dto.LoginRequest
import com.example.demo.dto.RegisterRequest
import com.example.demo.exception.BadRequestException
import com.example.demo.exception.ConflictException
import com.example.demo.exception.ForbiddenException
import com.example.demo.model.User
import com.example.demo.repository.UserRepository
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: BCryptPasswordEncoder
) {
    fun register(request: RegisterRequest): AuthResponse {
        val name = request.name.trim()
        val email = normalizeEmail(request.email)

        validateRegisterRequest(name, email, request.password)

        if (userRepository.existsByEmail(email)) {
            throw ConflictException("Email already exists")
        }

        val passwordHash = passwordEncoder.encode(request.password)
            ?: throw BadRequestException("Could not hash password")

        val user = User(
            name = name,
            email = email,
            passwordHash = passwordHash,
            role = "USER"
        )

        return userRepository.save(user).toAuthResponse()
    }

    fun login(request: LoginRequest): AuthResponse {
        val email = normalizeEmail(request.email)

        if (email.isBlank() || request.password.isBlank()) {
            throw BadRequestException("Invalid credentials")
        }

        val user = userRepository.findByEmail(email)
            ?: throw BadRequestException("Invalid credentials")

        if (user.role == "BANNED") {
            throw ForbiddenException("Your account has been banned.")
        }

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw BadRequestException("Invalid credentials")
        }

        return user.toAuthResponse()
    }

    private fun validateRegisterRequest(name: String, email: String, password: String) {
        if (name.isBlank()) {
            throw BadRequestException("Name cannot be blank")
        }

        if (email.isBlank()) {
            throw BadRequestException("Email cannot be blank")
        }

        if (password.length < 4) {
            throw BadRequestException("Password must be at least 4 characters")
        }
    }

    private fun normalizeEmail(email: String): String {
        return email.trim().lowercase()
    }

    private fun User.toAuthResponse(): AuthResponse {
        return AuthResponse(
            id = id ?: 0L,
            name = name,
            email = email,
            role = role
        )
    }
}
