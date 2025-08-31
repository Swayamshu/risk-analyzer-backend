package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.RiskAnalysisResponse
import com.swayamshu.projects.riskanalyzer.repository.PortfolioRepository
import org.springframework.stereotype.Service
import kotlin.random.Random


@Service
class RiskService(
    private val portfolioRepository: PortfolioRepository
) {
    fun analyzePortfolio(portfolioId: Long): RiskAnalysisResponse {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found") }

        // TODO - Mocked risk calculations for v1
        val metrics = mapOf(
            "VaR" to Random.nextDouble(0.05, 0.2),
            "SharpeRatio" to Random.nextDouble(0.5, 1.5),
            "Volatility" to Random.nextDouble(0.1, 0.3),
            "Beta" to Random.nextDouble(0.8, 1.2)
        )

        return RiskAnalysisResponse(portfolio.id, metrics)
    }
}
