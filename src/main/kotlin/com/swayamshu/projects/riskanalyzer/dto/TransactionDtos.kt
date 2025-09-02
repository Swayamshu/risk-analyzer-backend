package com.swayamshu.projects.riskanalyzer.dto

import com.swayamshu.projects.riskanalyzer.entity.TransactionType
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

// Transaction Management DTOs
data class CreateTransactionRequest(
    @field:NotNull(message = "Portfolio ID is required")
    val portfolioId: UUID,

    @field:NotNull(message = "Asset ID is required")
    val assetId: UUID,

    @field:NotNull(message = "Transaction type is required")
    val transactionType: TransactionType,

    @field:NotNull(message = "Quantity is required")
    @field:Positive(message = "Quantity must be positive")
    val quantity: BigDecimal,

    @field:NotNull(message = "Price per unit is required")
    @field:Positive(message = "Price per unit must be positive")
    val pricePerUnit: BigDecimal,

    @field:NotNull(message = "Transaction date is required")
    val transactionDate: LocalDateTime,

    val brokerageFee: BigDecimal = BigDecimal.ZERO,
    val taxes: BigDecimal = BigDecimal.ZERO,
    val otherCharges: BigDecimal = BigDecimal.ZERO,
    val notes: String? = null
)

data class TransactionResponse(
    val id: UUID,
    val portfolioId: UUID,
    val portfolioName: String,
    val assetId: UUID,
    val assetSymbol: String,
    val assetName: String,
    val transactionType: TransactionType,
    val quantity: BigDecimal,
    val pricePerUnit: BigDecimal,
    val totalAmount: BigDecimal,
    val netAmount: BigDecimal,
    val transactionDate: LocalDateTime,
    val brokerageFee: BigDecimal,
    val taxes: BigDecimal,
    val otherCharges: BigDecimal,
    val notes: String?,
    val isSipTransaction: Boolean,
    val createdAt: LocalDateTime
)

data class TransactionSummaryResponse(
    val portfolioId: UUID,
    val totalTransactions: Int,
    val totalInvested: BigDecimal,
    val totalRedeemed: BigDecimal,
    val netInvestment: BigDecimal,
    val totalBrokerageFees: BigDecimal,
    val totalTaxes: BigDecimal,
    val dateRange: DateRangeDto
)

data class DateRangeDto(
    val startDate: LocalDateTime,
    val endDate: LocalDateTime
)
