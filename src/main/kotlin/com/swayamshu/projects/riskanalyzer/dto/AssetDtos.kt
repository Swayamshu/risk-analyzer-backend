package com.swayamshu.projects.riskanalyzer.dto

import com.swayamshu.projects.riskanalyzer.entity.AssetType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

// Asset Management DTOs
data class CreateAssetRequest(
    @field:NotBlank(message = "Symbol is required")
    @field:Size(max = 50, message = "Symbol must not exceed 50 characters")
    val symbol: String,

    @field:NotBlank(message = "Asset name is required")
    @field:Size(max = 200, message = "Asset name must not exceed 200 characters")
    val name: String,

    @field:NotNull(message = "Asset type is required")
    val assetType: AssetType,

    val sector: String? = null,
    val industry: String? = null,
    val exchange: String? = null,
    val currency: String = "INR",
    val isin: String? = null
)

data class AssetResponse(
    val id: UUID,
    val symbol: String,
    val name: String,
    val assetType: AssetType,
    val sector: String?,
    val industry: String?,
    val exchange: String?,
    val currency: String,
    val isin: String?,
    val currentPrice: BigDecimal? = null,
    val lastUpdated: LocalDateTime? = null,
    val isActive: Boolean
)

data class AssetSearchResponse(
    val id: UUID,
    val symbol: String,
    val name: String,
    val assetType: AssetType,
    val exchange: String?,
    val currentPrice: BigDecimal? = null
)

data class AssetPriceResponse(
    val assetId: UUID,
    val symbol: String,
    val currentPrice: BigDecimal,
    val previousClose: BigDecimal? = null,
    val changeAmount: BigDecimal? = null,
    val changePercentage: BigDecimal? = null,
    val lastUpdated: LocalDateTime
)
