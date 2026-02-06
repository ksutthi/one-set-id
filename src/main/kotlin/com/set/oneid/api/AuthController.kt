package com.set.oneid.api

import com.set.oneid.service.AuthRequest
import com.set.oneid.service.AuthResponse
import com.set.oneid.service.AuthService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(private val authService: AuthService) {

    // The endpoint Registry will call
    @PostMapping("/verify")
    fun verify(@RequestBody request: AuthRequest): AuthResponse {
        println("🔒 [SET One ID] Verifying request for user: ${request.userId} on channel: ${request.channelId}")

        return authService.verifyAccess(request)
    }
}