package com.set.oneid.core.repo

import com.set.oneid.core.model.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepo : JpaRepository<OneIdUser, String>

@Repository
interface ChannelRepo : JpaRepository<OneIdChannel, String>

@Repository
interface MatrixRepo : JpaRepository<AuthMatrix, Long> {
    // The "Brain Lookup" Query
    fun findByServiceAndFunctionCodeAndRole(
        service: String,
        functionCode: String,
        role: String
    ): AuthMatrix?
}