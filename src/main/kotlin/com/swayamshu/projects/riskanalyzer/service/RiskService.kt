package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.entity.RiskMetricResult
import com.swayamshu.projects.riskanalyzer.entity.RiskLevel
import com.swayamshu.projects.riskanalyzer.repository.*
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class RiskService(
    private val riskMetricResultRepository: RiskMetricResultRepository,
    private val portfolioRepository: PortfolioRepository,
    private val transactionRepository: TransactionRepository,
    private val assetRepository: AssetRepository,
    private val marketDataRepository: MarketDataRepository,
    private val restTemplate: RestTemplate = RestTemplate()
) {

    @Value("\${risk.engine.url:http://localhost:8001}")
    private lateinit var riskEngineUrl: String

    fun analyzePortfolio(portfolioId: UUID): RiskAnalysisResponse {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        try {
            // Prepare data for Risk Engine
            val riskEngineRequest = prepareRiskEngineRequest(portfolioId)

            // Call Python Risk Engine (placeholder for now)
            val riskEngineResponse = callRiskEngine(riskEngineRequest)

            // Store risk metrics
            val savedRiskMetric = saveRiskMetrics(portfolio.id, riskEngineResponse)

            // Return formatted response for frontend
            return formatRiskAnalysisResponse(portfolio.name, savedRiskMetric, riskEngineResponse)

        } catch (e: Exception) {
            // Fallback to basic risk calculation if Risk Engine is unavailable
            return performBasicRiskAnalysis(portfolioId)
        }
    }

    fun getRiskHistory(portfolioId: UUID): RiskHistoryResponse {
        val riskMetrics = riskMetricResultRepository.findByPortfolioIdOrderByAnalysisDateDesc(portfolioId)

        val historyData = riskMetrics.map { metric ->
            RiskMetricHistoryDto(
                date = metric.analysisDate,
                riskScore = metric.riskScore,
                riskLevel = metric.riskLevel,
                volatility = metric.volatility ?: BigDecimal.ZERO,
                sharpeRatio = metric.sharpeRatio ?: BigDecimal.ZERO,
                valueAtRisk = metric.valueAtRisk ?: BigDecimal.ZERO
            )
        }

        return RiskHistoryResponse(
            portfolioId = portfolioId,
            riskMetrics = historyData
        )
    }

    fun getLatestRiskMetrics(portfolioId: UUID): RiskAnalysisResponse? {
        val latestRisk = riskMetricResultRepository.findLatestByPortfolioId(portfolioId)
            .orElse(null) ?: return null

        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        return RiskAnalysisResponse(
            portfolioId = portfolioId,
            portfolioName = portfolio.name,
            analysisDate = latestRisk.analysisDate,
            riskScore = latestRisk.riskScore,
            riskLevel = latestRisk.riskLevel,
            riskDescription = getRiskDescription(latestRisk.riskLevel),
            metrics = RiskMetricsResponse(
                volatility = latestRisk.volatility ?: BigDecimal.ZERO,
                volatilityDescription = "Portfolio volatility measures price fluctuation",
                beta = latestRisk.beta ?: BigDecimal.ZERO,
                betaDescription = "Beta measures portfolio sensitivity to market movements",
                sharpeRatio = latestRisk.sharpeRatio ?: BigDecimal.ZERO,
                sharpeDescription = "Sharpe ratio measures risk-adjusted returns",
                valueAtRisk = latestRisk.valueAtRisk ?: BigDecimal.ZERO,
                varDescription = "Value at Risk estimates potential losses",
                diversificationScore = latestRisk.diversificationScore ?: BigDecimal.ZERO,
                diversificationDescription = "Diversification score measures portfolio spread",
                concentrationRisk = latestRisk.concentrationRisk ?: BigDecimal.ZERO,
                concentrationDescription = "Concentration risk measures over-exposure to single assets"
            ),
            recommendations = generateRecommendations(latestRisk),
            alerts = generateRiskAlerts(latestRisk)
        )
    }

    private fun prepareRiskEngineRequest(portfolioId: UUID): RiskEngineRequest {
        val transactions = transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId)

        // Calculate current portfolio composition
        val assetWeights = mutableMapOf<UUID, BigDecimal>()

        transactions.forEach { transaction ->
            val currentWeight = assetWeights[transaction.asset.id] ?: BigDecimal.ZERO
            when (transaction.transactionType.name) {
                "BUY", "SIP_INSTALLMENT" -> assetWeights[transaction.asset.id] = currentWeight + transaction.quantity
                "SELL" -> assetWeights[transaction.asset.id] = currentWeight - transaction.quantity
            }
        }

        val totalValue = assetWeights.values.sumOf { it }

        val assets = assetWeights.entries.mapNotNull { (assetId, quantity) ->
            if (quantity > BigDecimal.ZERO) {
                val asset = assetRepository.findById(assetId).orElse(null)
                val latestPrice = marketDataRepository.findLatestByAssetId(assetId).orElse(null)

                if (asset != null && latestPrice != null) {
                    AssetWeightDto(
                        symbol = asset.symbol,
                        assetType = asset.assetType,
                        weight = quantity.divide(totalValue, 4, RoundingMode.HALF_UP),
                        currentPrice = latestPrice.closePrice
                    )
                } else null
            } else null
        }

        return RiskEngineRequest(
            portfolioId = portfolioId,
            assets = assets
        )
    }

    private fun callRiskEngine(request: RiskEngineRequest): RiskEngineResponse {
        return try {
            restTemplate.postForObject(
                "$riskEngineUrl/api/risk/analyze",
                request,
                RiskEngineResponse::class.java
            ) ?: throw RestClientException("Risk Engine returned null response")
        } catch (e: RestClientException) {
            // Return mock response for development
            createMockRiskEngineResponse(request)
        }
    }

    private fun createMockRiskEngineResponse(request: RiskEngineRequest): RiskEngineResponse {
        return RiskEngineResponse(
            portfolioId = request.portfolioId,
            riskScore = BigDecimal("65.5"),
            riskLevel = RiskLevel.MODERATE,
            metrics = RiskMetricsDto(
                volatility = BigDecimal("0.15"),
                beta = BigDecimal("1.05"),
                sharpeRatio = BigDecimal("0.85"),
                valueAtRisk = BigDecimal("0.08"),
                expectedShortfall = BigDecimal("0.12"),
                maxDrawdown = BigDecimal("0.18"),
                diversificationScore = BigDecimal("75.0"),
                concentrationRisk = BigDecimal("25.0")
            ),
            analysisDate = LocalDateTime.now()
        )
    }

    private fun saveRiskMetrics(portfolioId: UUID, response: RiskEngineResponse): RiskMetricResult {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found") }

        val riskMetric = RiskMetricResult(
            portfolio = portfolio,
            analysisDate = response.analysisDate,
            riskScore = response.riskScore,
            riskLevel = response.riskLevel,
            volatility = response.metrics.volatility,
            beta = response.metrics.beta,
            sharpeRatio = response.metrics.sharpeRatio,
            valueAtRisk = response.metrics.valueAtRisk,
            expectedShortfall = response.metrics.expectedShortfall,
            maxDrawdown = response.metrics.maxDrawdown,
            diversificationScore = response.metrics.diversificationScore,
            concentrationRisk = response.metrics.concentrationRisk
        )

        return riskMetricResultRepository.save(riskMetric)
    }

    private fun performBasicRiskAnalysis(portfolioId: UUID): RiskAnalysisResponse {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        // Basic risk calculation logic (placeholder)
        val basicRiskScore = BigDecimal("50.0") // Default moderate risk
        val riskLevel = RiskLevel.MODERATE

        return RiskAnalysisResponse(
            portfolioId = portfolioId,
            portfolioName = portfolio.name,
            analysisDate = LocalDateTime.now(),
            riskScore = basicRiskScore,
            riskLevel = riskLevel,
            riskDescription = getRiskDescription(riskLevel),
            metrics = RiskMetricsResponse(
                volatility = BigDecimal("0.10"),
                volatilityDescription = "Basic volatility estimate",
                beta = BigDecimal("1.00"),
                betaDescription = "Market neutral beta",
                sharpeRatio = BigDecimal("0.50"),
                sharpeDescription = "Basic Sharpe ratio estimate",
                valueAtRisk = BigDecimal("0.05"),
                varDescription = "Basic VaR estimate",
                diversificationScore = BigDecimal("60.0"),
                diversificationDescription = "Basic diversification score",
                concentrationRisk = BigDecimal("40.0"),
                concentrationDescription = "Basic concentration risk"
            ),
            recommendations = listOf("Consider diversifying your portfolio", "Monitor risk regularly"),
            alerts = emptyList()
        )
    }

    private fun formatRiskAnalysisResponse(
        portfolioName: String,
        riskMetric: RiskMetricResult,
        engineResponse: RiskEngineResponse
    ): RiskAnalysisResponse {
        return RiskAnalysisResponse(
            portfolioId = riskMetric.portfolio.id,
            portfolioName = portfolioName,
            analysisDate = riskMetric.analysisDate,
            riskScore = riskMetric.riskScore,
            riskLevel = riskMetric.riskLevel,
            riskDescription = getRiskDescription(riskMetric.riskLevel),
            metrics = RiskMetricsResponse(
                volatility = riskMetric.volatility ?: BigDecimal.ZERO,
                volatilityDescription = "Portfolio volatility measures price fluctuation",
                beta = riskMetric.beta ?: BigDecimal.ZERO,
                betaDescription = "Beta measures portfolio sensitivity to market movements",
                sharpeRatio = riskMetric.sharpeRatio ?: BigDecimal.ZERO,
                sharpeDescription = "Sharpe ratio measures risk-adjusted returns",
                valueAtRisk = riskMetric.valueAtRisk ?: BigDecimal.ZERO,
                varDescription = "Value at Risk estimates potential losses",
                diversificationScore = riskMetric.diversificationScore ?: BigDecimal.ZERO,
                diversificationDescription = "Diversification score measures portfolio spread",
                concentrationRisk = riskMetric.concentrationRisk ?: BigDecimal.ZERO,
                concentrationDescription = "Concentration risk measures over-exposure to single assets"
            ),
            recommendations = generateRecommendations(riskMetric),
            alerts = generateRiskAlerts(riskMetric)
        )
    }

    private fun getRiskDescription(riskLevel: RiskLevel): String {
        return when (riskLevel) {
            RiskLevel.VERY_LOW -> "Very low risk portfolio with stable returns"
            RiskLevel.LOW -> "Low risk portfolio suitable for conservative investors"
            RiskLevel.MODERATE -> "Moderate risk portfolio with balanced growth potential"
            RiskLevel.HIGH -> "High risk portfolio with potential for higher returns"
            RiskLevel.VERY_HIGH -> "Very high risk portfolio requiring careful monitoring"
        }
    }

    private fun generateRecommendations(riskMetric: RiskMetricResult): List<String> {
        val recommendations = mutableListOf<String>()

        if (riskMetric.concentrationRisk != null && riskMetric.concentrationRisk!! > BigDecimal("50")) {
            recommendations.add("Consider diversifying your portfolio to reduce concentration risk")
        }

        if (riskMetric.volatility != null && riskMetric.volatility!! > BigDecimal("0.20")) {
            recommendations.add("High volatility detected - consider adding defensive assets")
        }

        if (riskMetric.sharpeRatio != null && riskMetric.sharpeRatio!! < BigDecimal("0.50")) {
            recommendations.add("Low risk-adjusted returns - review asset allocation")
        }

        return recommendations.ifEmpty { listOf("Portfolio is well-balanced") }
    }

    private fun generateRiskAlerts(riskMetric: RiskMetricResult): List<RiskAlertDto> {
        val alerts = mutableListOf<RiskAlertDto>()

        if (riskMetric.riskLevel == RiskLevel.VERY_HIGH) {
            alerts.add(RiskAlertDto(
                type = "HIGH_RISK",
                severity = "HIGH",
                message = "Portfolio risk level is very high",
                recommendation = "Consider rebalancing to reduce risk"
            ))
        }

        return alerts
    }
}
