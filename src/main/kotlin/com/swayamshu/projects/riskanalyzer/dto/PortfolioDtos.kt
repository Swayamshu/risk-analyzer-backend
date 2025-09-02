package com.swayamshu.projects.riskanalyzer.dto

import com.swayamshu.projects.riskanalyzer.entity.InvestmentObjective
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

// Portfolio Management DTOs
data class CreatePortfolioRequest(
    @field:NotNull(message = "User ID is required")
    val userId: UUID,

    @field:NotBlank(message = "Portfolio name is required")
    @field:Size(max = 100, message = "Portfolio name must not exceed 100 characters")
    val name: String,

    @field:Size(max = 500, message = "Description must not exceed 500 characters")
    val description: String? = null,

    val targetAmount: BigDecimal? = null,
    val targetDate: LocalDateTime? = null,
    val investmentObjective: InvestmentObjective = InvestmentObjective.WEALTH_CREATION
)

data class UpdatePortfolioRequest(
    @field:Size(max = 100, message = "Portfolio name must not exceed 100 characters")
    val name: String? = null,

    @field:Size(max = 500, message = "Description must not exceed 500 characters")
    val description: String? = null,

    val targetAmount: BigDecimal? = null,
    val targetDate: LocalDateTime? = null,
    val investmentObjective: InvestmentObjective? = null
)

data class PortfolioResponse(
    val id: UUID,
    val name: String,
    val description: String?,
    val userId: UUID,
    val targetAmount: BigDecimal?,
    val targetDate: LocalDateTime?,
    val investmentObjective: InvestmentObjective,
    val createdAt: LocalDateTime,
    val currentValue: BigDecimal = BigDecimal.ZERO,
    val totalInvested: BigDecimal = BigDecimal.ZERO,
    val gainLoss: BigDecimal = BigDecimal.ZERO,
    val gainLossPercentage: BigDecimal = BigDecimal.ZERO,
    val numberOfAssets: Int = 0
)

data class PortfolioCompositionResponse(
    val portfolioId: UUID,
    val portfolioName: String,
    val totalValue: BigDecimal,
    val assetAllocations: List<AssetAllocationDto>,
    val sectorAllocations: List<SectorAllocationDto>,
    val assetTypeAllocations: List<AssetTypeAllocationDto>
)

data class AssetAllocationDto(
    val assetId: UUID,
    val symbol: String,
    val name: String,
    val quantity: BigDecimal,
    val currentPrice: BigDecimal,
    val currentValue: BigDecimal,
    val weightage: BigDecimal,
    val gainLoss: BigDecimal,
    val gainLossPercentage: BigDecimal
)

data class SectorAllocationDto(
    val sector: String,
    val value: BigDecimal,
    val weightage: BigDecimal
)

data class AssetTypeAllocationDto(
    val assetType: String,
    val value: BigDecimal,
    val weightage: BigDecimal
)
