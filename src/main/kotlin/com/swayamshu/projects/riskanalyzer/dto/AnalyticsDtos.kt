package com.swayamshu.projects.riskanalyzer.dto

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

// Analytics DTOs for Performance Calculations
data class PortfolioPerformanceResponse(
    val portfolioId: UUID,
    val portfolioName: String,
    val currentValue: BigDecimal,
    val totalInvested: BigDecimal,
    val gainLoss: BigDecimal,
    val gainLossPercentage: BigDecimal,
    val returns: ReturnsDto,
    val benchmarkComparison: BenchmarkComparisonDto? = null,
    val performanceChart: List<PerformanceDataPointDto>
)

data class ReturnsDto(
    val simpleReturn: BigDecimal,
    val cagr: BigDecimal,
    val xirr: BigDecimal,
    val timeWeightedReturn: BigDecimal,
    val annualizedReturn: BigDecimal,
    val annualizedVolatility: BigDecimal
)

data class BenchmarkComparisonDto(
    val benchmarkName: String,
    val benchmarkReturn: BigDecimal,
    val outperformance: BigDecimal,
    val trackingError: BigDecimal,
    val informationRatio: BigDecimal
)

data class PerformanceDataPointDto(
    val date: LocalDateTime,
    val portfolioValue: BigDecimal,
    val returnPercentage: BigDecimal,
    val benchmarkValue: BigDecimal? = null
)

data class AssetPerformanceResponse(
    val assetId: UUID,
    val symbol: String,
    val name: String,
    val quantity: BigDecimal,
    val averageBuyPrice: BigDecimal,
    val currentPrice: BigDecimal,
    val currentValue: BigDecimal,
    val totalInvested: BigDecimal,
    val gainLoss: BigDecimal,
    val gainLossPercentage: BigDecimal,
    val weightInPortfolio: BigDecimal,
    val dividendsReceived: BigDecimal = BigDecimal.ZERO
)

data class PortfolioAnalyticsResponse(
    val portfolioId: UUID,
    val analysisDate: LocalDateTime,
    val totalValue: BigDecimal,
    val totalInvested: BigDecimal,
    val returns: ReturnsDto,
    val assetAllocation: List<AssetAllocationDto>,
    val sectorAllocation: List<SectorAllocationDto>,
    val topPerformers: List<AssetPerformanceResponse>,
    val bottomPerformers: List<AssetPerformanceResponse>,
    val diversificationMetrics: DiversificationMetricsDto
)

data class DiversificationMetricsDto(
    val numberOfAssets: Int,
    val herfindahlIndex: BigDecimal,
    val diversificationRatio: BigDecimal,
    val concentrationRisk: BigDecimal,
    val sectorConcentration: Map<String, BigDecimal>
)

data class UserAnalyticsResponse(
    val userId: UUID,
    val totalPortfolios: Int,
    val totalInvestment: BigDecimal,
    val totalCurrentValue: BigDecimal,
    val totalGainLoss: BigDecimal,
    val totalGainLossPercentage: BigDecimal,
    val overallReturns: ReturnsDto,
    val portfolioSummaries: List<PortfolioSummaryDto>,
    val assetTypeAllocation: List<AssetTypeAllocationDto>,
    val monthlyInvestmentTrend: List<MonthlyInvestmentDto>
)

data class PortfolioSummaryDto(
    val portfolioId: UUID,
    val name: String,
    val currentValue: BigDecimal,
    val gainLossPercentage: BigDecimal,
    val riskLevel: String
)

data class MonthlyInvestmentDto(
    val month: String,
    val investment: BigDecimal,
    val returns: BigDecimal
)
