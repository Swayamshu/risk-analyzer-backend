package com.swayamshu.projects.riskanalyzer.dto

import com.swayamshu.projects.riskanalyzer.entity.SIPFrequency
import com.swayamshu.projects.riskanalyzer.entity.SIPStatus
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

// SIP Management DTOs
data class CreateSIPRequest(
    @field:NotNull(message = "Portfolio ID is required")
    val portfolioId: UUID,

    @field:NotNull(message = "Asset ID is required")
    val assetId: UUID,

    @field:NotNull(message = "SIP amount is required")
    @field:Positive(message = "SIP amount must be positive")
    val sipAmount: BigDecimal,

    @field:NotNull(message = "Frequency is required")
    val frequency: SIPFrequency,

    @field:NotNull(message = "Start date is required")
    val startDate: LocalDateTime,

    val endDate: LocalDateTime? = null,
    val totalInstallments: Int? = null
)

data class UpdateSIPRequest(
    val sipAmount: BigDecimal? = null,
    val frequency: SIPFrequency? = null,
    val endDate: LocalDateTime? = null,
    val status: SIPStatus? = null
)

data class SIPResponse(
    val id: UUID,
    val portfolioId: UUID,
    val portfolioName: String,
    val assetId: UUID,
    val assetSymbol: String,
    val assetName: String,
    val sipAmount: BigDecimal,
    val frequency: SIPFrequency,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime?,
    val nextExecutionDate: LocalDateTime,
    val totalInstallments: Int?,
    val completedInstallments: Int,
    val status: SIPStatus,
    val totalInvested: BigDecimal,
    val currentValue: BigDecimal,
    val gainLoss: BigDecimal,
    val createdAt: LocalDateTime
)

data class SIPSummaryResponse(
    val portfolioId: UUID,
    val totalActiveSIPs: Int,
    val totalMonthlySIPAmount: BigDecimal,
    val totalSIPInvested: BigDecimal,
    val totalSIPValue: BigDecimal,
    val totalSIPGainLoss: BigDecimal,
    val nextExecutionDate: LocalDateTime?
)
