package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*

@Entity
@Table(name = "risk_metrics")
data class RiskMetricResult(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val metric: String,

    @Column(nullable = false)
    val value: Double,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id")
    val portfolio: Portfolio
)
