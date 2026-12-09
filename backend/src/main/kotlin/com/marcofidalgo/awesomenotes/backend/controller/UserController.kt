package com.marcofidalgo.awesomenotes.backend.controller

import com.marcofidalgo.awesomenotes.backend.dto.user.LoginRequest
import com.marcofidalgo.awesomenotes.backend.dto.user.RegisterUserRequest
import com.marcofidalgo.awesomenotes.backend.dto.user.UserResponse
import com.marcofidalgo.awesomenotes.backend.mapper.toResponse
import com.marcofidalgo.awesomenotes.backend.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService
) {

    @PostMapping("/register")
    fun register(
        @Valid @RequestBody request: RegisterUserRequest
    ): ResponseEntity<UserResponse> {

        val user = userService.register(
            username = request.username,
            password = request.password
        )

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(user.toResponse())
    }

    @PostMapping("/login")
    fun login(
        @Valid @RequestBody request: LoginRequest
    ): ResponseEntity<UserResponse> {

        val user = userService.login(
            username = request.username,
            password = request.password
        )

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(user.toResponse())
    }
}