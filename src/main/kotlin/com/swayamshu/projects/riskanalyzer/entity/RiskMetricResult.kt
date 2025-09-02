package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(
    name = "risk_metrics",
    indexes = [Index(name = "idx_portfolio_date", columnList = "portfolio_id, analysis_date")]
)
data class RiskMetricResult(
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", updatable = false, nullable = false)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    val portfolio: Portfolio,

    @Column(name = "analysis_date", nullable = false)
    val analysisDate: LocalDateTime,

    @Column(name = "risk_score", nullable = false, precision = 5, scale = 2)
    val riskScore: BigDecimal,

    @Column(name = "risk_level", nullable = false)
    @Enumerated(EnumType.STRING)
    val riskLevel: RiskLevel,

    // Core Risk Metrics
    @Column(precision = 10, scale = 6)
    val volatility: BigDecimal? = null,

    @Column(precision = 10, scale = 6)
    val beta: BigDecimal? = null,

    @Column(name = "sharpe_ratio", precision = 10, scale = 6)
    val sharpeRatio: BigDecimal? = null,

    @Column(name = "value_at_risk", precision = 10, scale = 6)
    val valueAtRisk: BigDecimal? = null,

    @Column(name = "expected_shortfall", precision = 10, scale = 6)
    val expectedShortfall: BigDecimal? = null,

    @Column(name = "max_drawdown", precision = 10, scale = 6)
    val maxDrawdown: BigDecimal? = null,

    // Portfolio Composition Metrics
    @Column(name = "diversification_score", precision = 5, scale = 2)
    val diversificationScore: BigDecimal? = null,

    @Column(name = "concentration_risk", precision = 5, scale = 2)
    val concentrationRisk: BigDecimal? = null,

    // Correlation and other metrics stored as JSON
    @Column(name = "additional_metrics", columnDefinition = "TEXT")
    val additionalMetrics: String? = null,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class RiskLevel {
    VERY_LOW, LOW, MODERATE, HIGH, VERY_HIGH
}
