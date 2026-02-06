package com.set.oneid.engine

import org.springframework.stereotype.Service

data class RiskInput(
    val channelBaseRisk: Int,
    val deviceTrustScore: Int, // 0-100
    val isForeignIp: Boolean,
    val hourOfDay: Int
)

@Service
class RiskEngine {

    /**
     * Calculates a Risk Score from 0 (Safe) to 100 (Critical).
     */
    fun calculateRisk(input: RiskInput): Int {
        var score = 0

        // 1. Start with Channel Risk (e.g., Internet = 50)
        score += input.channelBaseRisk

        // 2. Device Mitigation (Trusted devices reduce risk)
        // If device trust is 100, we reduce risk by 30 points.
        val mitigation = (input.deviceTrustScore * 0.3).toInt()
        score -= mitigation

        // 3. Geo-Location Penalty
        if (input.isForeignIp) {
            score += 40 // Major penalty
        }

        // 4. Time of Day Penalty (Late night trading is suspicious)
        if (input.hourOfDay < 6 || input.hourOfDay > 22) {
            score += 20
        }

        // Clamp result between 0 and 100
        return score.coerceIn(0, 100)
    }
}