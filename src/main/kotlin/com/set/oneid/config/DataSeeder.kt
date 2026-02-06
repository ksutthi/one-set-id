package com.set.oneid.config

import com.set.oneid.core.model.*
import com.set.oneid.core.repo.*
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DataSeeder {

    @Bean
    fun initData(
        userRepo: UserRepo,
        channelRepo: ChannelRepo,
        matrixRepo: MatrixRepo
    ) = CommandLineRunner {

        // 1. Force Save User "john.doe"
        if (!userRepo.existsById("john.doe")) {
            userRepo.save(
                OneIdUser(
                    userId = "john.doe",
                    fullName = "John Doe",
                    orgId = "BROKER_01",
                    type = UserType.HUMAN
                )
            )
            println("✅ User 'john.doe' Seeded")
        }

        // 2. Force Save Rule (Registry / Approve Payment)
        val existingRule = matrixRepo.findByServiceAndFunctionCodeAndRole(
            "REGISTRY", "APPROVE_PAYMENT", "MAKER"
        )
        if (existingRule == null) {
            matrixRepo.save(
                AuthMatrix(
                    service = "REGISTRY",
                    functionCode = "APPROVE_PAYMENT",
                    role = "MAKER",
                    maxRisk = 40,
                    maxAmount = 1_000_000.0,
                    requireMfa = true
                )
            )
            println("✅ Auth Matrix Rule Seeded")
        }
    }
}