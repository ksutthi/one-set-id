package com.set.oneid.core.model

import jakarta.persistence.*
import java.time.LocalDateTime

// 1. The Human/Bot Identity
@Entity
@Table(name = "ONEID_USER")
class OneIdUser(
    @Id
    @Column(length = 50)
    val userId: String, // "john.doe"

    @Column(nullable = false)
    val fullName: String,

    @Column(nullable = false)
    val orgId: String, // "BROKER_01"

    @Enumerated(EnumType.STRING)
    val type: UserType = UserType.HUMAN,

    @Enumerated(EnumType.STRING)
    val status: UserStatus = UserStatus.ACTIVE,

    @Column(name = "ms_object_id")
    val microsoftObjectId: String? = null // Link to Azure AD
) {
    var lastLogin: LocalDateTime? = null
}

enum class UserType { HUMAN, SYSTEM, BOT }
enum class UserStatus { ACTIVE, SUSPENDED, LOCKED }

// 2. The Device (Hardware Binding)
@Entity
@Table(name = "ONEID_DEVICE")
class OneIdDevice(
    @Id
    @Column(length = 50)
    val deviceId: String, // UUID

    @Column(name = "owner_user_id")
    val ownerUserId: String,

    val modelName: String,

    @Column(nullable = false)
    var trustScore: Int = 50, // 0-100

    var lastSeen: LocalDateTime = LocalDateTime.now()
)

// 3. The Channel (Entry Point)
@Entity
@Table(name = "ONEID_CHANNEL")
class OneIdChannel(
    @Id
    @Column(length = 20)
    val channelCode: String, // "MOBILE_IOS"

    val baseRisk: Int // e.g. 10
)