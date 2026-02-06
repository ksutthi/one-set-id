package com.set.oneid.service

import com.set.oneid.core.repo.MatrixRepo
import com.set.oneid.core.repo.UserRepo // <--- 1. Import UserRepo
import com.set.oneid.engine.RiskEngine
import com.set.oneid.engine.RiskInput
import org.springframework.stereotype.Service

// Input DTO
data class AuthRequest(
    val userId: String,
    val service: String,
    val function: String,
    val role: String,
    val amount: Double,
    val channelId: String,
    val deviceTrust: Int,
    val ipAddress: String
)

// Output DTO
data class AuthResponse(
    val allowed: Boolean,
    val riskScore: Int,
    val reason: String,
    val requireMfa: Boolean = false
)

@Service
class AuthService(
    private val matrixRepo: MatrixRepo,
    private val userRepo: UserRepo, // <--- 2. Inject UserRepo
    private val riskEngine: RiskEngine
) {

    fun verifyAccess(req: AuthRequest): AuthResponse {

        // --- STEP 1: AUTHENTICATION (Who are you?) ---
        val userExists = userRepo.existsById(req.userId)

        if (!userExists) {
            println("⛔ USER UNKNOWN: ${req.userId}")
            return AuthResponse(false, 100, "DENIED: User '${req.userId}' not found.")
        }
        // ---------------------------------------------

        // --- STEP 2: RISK ENGINE (Where are you?) ---
        val riskScore = riskEngine.calculateRisk(
            RiskInput(
                channelBaseRisk = 10,
                deviceTrustScore = req.deviceTrust,
                isForeignIp = !req.ipAddress.startsWith("203."),
                hourOfDay = 14
            )
        )

        // --- STEP 3: AUTHORIZATION (What can you do?) ---
        val rule = matrixRepo.findByServiceAndFunctionCodeAndRole(
            req.service, req.function, req.role
        )

        if (rule == null) {
            return AuthResponse(false, riskScore, "DENIED: No Policy found for this action.")
        }

        if (riskScore > rule.maxRisk) {
            return AuthResponse(false, riskScore, "DENIED: Risk Score $riskScore exceeds limit ${rule.maxRisk}")
        }

        if (req.amount > rule.maxAmount) {
            return AuthResponse(false, riskScore, "DENIED: Amount ${req.amount} exceeds limit ${rule.maxAmount}")
        }

        return AuthResponse(
            allowed = true,
            riskScore = riskScore,
            reason = "APPROVED",
            requireMfa = rule.requireMfa
        )
    }
}