package com.swayamshu.projects.riskanalyzer.dto

import com.swayamshu.projects.riskanalyzer.entity.RiskLevel
import com.swayamshu.projects.riskanalyzer.entity.AssetType
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

// Risk Analysis DTOs for Python Risk Engine Communication
data class RiskEngineRequest(
    val portfolioId: UUID,
    val assets: List<AssetWeightDto>,
    val timeHorizon: Int = 252, // Trading days (1 year)
    val confidenceLevel: Double = 0.95
)

data class AssetWeightDto(
    val symbol: String,
    val assetType: AssetType,
    val weight: BigDecimal,
    val currentPrice: BigDecimal,
    val historicalPrices: List<BigDecimal>? = null
)

data class RiskEngineResponse(
    val portfolioId: UUID,
    val riskScore: BigDecimal,
    val riskLevel: RiskLevel,
    val metrics: RiskMetricsDto,
    val simulationResults: SimulationResultsDto? = null,
    val analysisDate: LocalDateTime
)

data class RiskMetricsDto(
    val volatility: BigDecimal,
    val beta: BigDecimal,
    val sharpeRatio: BigDecimal,
    val valueAtRisk: BigDecimal,
    val expectedShortfall: BigDecimal,
    val maxDrawdown: BigDecimal,
    val diversificationScore: BigDecimal,
    val concentrationRisk: BigDecimal,
    val correlationMatrix: Map<String, Map<String, BigDecimal>>? = null
)

data class SimulationResultsDto(
    val scenarioAnalysis: List<ScenarioDto>,
    val probabilityDistribution: List<ProbabilityPointDto>,
    val expectedReturn: BigDecimal,
    val worstCase: BigDecimal,
    val bestCase: BigDecimal
)

data class ScenarioDto(
    val scenario: String,
    val probability: BigDecimal,
    val expectedReturn: BigDecimal,
    val portfolioValue: BigDecimal
)

data class ProbabilityPointDto(
    val returnPercentage: BigDecimal,
    val probability: BigDecimal
)

// Risk Analysis Response DTOs for Frontend
data class RiskAnalysisResponse(
    val portfolioId: UUID,
    val portfolioName: String,
    val analysisDate: LocalDateTime,
    val riskScore: BigDecimal,
    val riskLevel: RiskLevel,
    val riskDescription: String,
    val metrics: RiskMetricsResponse,
    val recommendations: List<String>,
    val alerts: List<RiskAlertDto>
)

data class RiskMetricsResponse(
    val volatility: BigDecimal,
    val volatilityDescription: String,
    val beta: BigDecimal,
    val betaDescription: String,
    val sharpeRatio: BigDecimal,
    val sharpeDescription: String,
    val valueAtRisk: BigDecimal,
    val varDescription: String,
    val diversificationScore: BigDecimal,
    val diversificationDescription: String,
    val concentrationRisk: BigDecimal,
    val concentrationDescription: String
)

data class RiskAlertDto(
    val type: String,
    val severity: String,
    val message: String,
    val recommendation: String
)

data class RiskHistoryResponse(
    val portfolioId: UUID,
    val riskMetrics: List<RiskMetricHistoryDto>
)

data class RiskMetricHistoryDto(
    val date: LocalDateTime,
    val riskScore: BigDecimal,
    val riskLevel: RiskLevel,
    val volatility: BigDecimal,
    val sharpeRatio: BigDecimal,
    val valueAtRisk: BigDecimal
)
