package com.swayamshu.projects.riskanalyzer.dto

data class RiskAnalysisResponse(
    val portfolioId: Long,
    val metrics: Map<String, Double>
)
