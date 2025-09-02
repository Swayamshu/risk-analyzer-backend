package com.swayamshu.projects.riskanalyzer.dto

import com.swayamshu.projects.riskanalyzer.entity.RiskTolerance
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime
import java.util.UUID

// User Management DTOs
data class CreateUserRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(max = 100, message = "Name must not exceed 100 characters")
    val name: String,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Valid email is required")
    @field:Size(max = 255, message = "Email must not exceed 255 characters")
    val email: String,

    val phoneNumber: String? = null,
    val dateOfBirth: LocalDateTime? = null,
    val riskTolerance: RiskTolerance = RiskTolerance.MODERATE
)

data class UpdateUserRequest(
    @field:Size(max = 100, message = "Name must not exceed 100 characters")
    val name: String? = null,

    val phoneNumber: String? = null,
    val dateOfBirth: LocalDateTime? = null,
    val riskTolerance: RiskTolerance? = null
)

data class UserResponse(
    val id: UUID,
    val name: String,
    val email: String,
    val phoneNumber: String?,
    val dateOfBirth: LocalDateTime?,
    val riskTolerance: RiskTolerance,
    val createdAt: LocalDateTime,
    val portfolioCount: Int = 0
)

data class UserSummaryResponse(
    val id: UUID,
    val name: String,
    val email: String,
    val totalPortfolios: Int,
    val totalInvestment: String,
    val totalCurrentValue: String,
    val totalGainLoss: String,
    val totalGainLossPercentage: String
)
