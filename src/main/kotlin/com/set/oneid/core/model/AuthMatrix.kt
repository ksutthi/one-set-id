package com.set.oneid.core.model

import jakarta.persistence.*

@Entity
@Table(name = "ONEID_MATRIX")
class AuthMatrix(  // <--- No ".kt" here!
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    // Context
    val service: String,

    @Column(nullable = false)
    val functionCode: String,

    val role: String,

    // Constraints
    val maxRisk: Int = 100,
    val maxAmount: Double = 0.0,
    val requireMfa: Boolean = false
)