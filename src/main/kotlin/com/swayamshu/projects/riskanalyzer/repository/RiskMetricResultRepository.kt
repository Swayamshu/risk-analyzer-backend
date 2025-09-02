package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.RiskMetricResult
import com.swayamshu.projects.riskanalyzer.entity.RiskLevel
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime
import java.util.Optional
import java.util.UUID

interface RiskMetricResultRepository : JpaRepository<RiskMetricResult, UUID> {

    fun findByPortfolioIdOrderByAnalysisDateDesc(portfolioId: UUID): List<RiskMetricResult>

    @Query("SELECT r FROM RiskMetricResult r WHERE r.portfolio.id = :portfolioId ORDER BY r.analysisDate DESC LIMIT 1")
    fun findLatestByPortfolioId(@Param("portfolioId") portfolioId: UUID): Optional<RiskMetricResult>

    fun findByPortfolioIdAndAnalysisDateBetween(
        portfolioId: UUID,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): List<RiskMetricResult>

    fun findByRiskLevel(riskLevel: RiskLevel): List<RiskMetricResult>

    @Query("SELECT COUNT(r) FROM RiskMetricResult r WHERE r.portfolio.id = :portfolioId")
    fun countByPortfolioId(@Param("portfolioId") portfolioId: UUID): Long
}
