package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "portfolios")
data class Portfolio(
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", updatable = false, nullable = false)
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, length = 100)
    val name: String,

    @Column(length = 500)
    val description: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Column(name = "target_amount")
    val targetAmount: BigDecimal? = null,

    @Column(name = "target_date")
    val targetDate: LocalDateTime? = null,

    @Column(name = "investment_objective")
    @Enumerated(EnumType.STRING)
    val investmentObjective: InvestmentObjective = InvestmentObjective.WEALTH_CREATION,

    @OneToMany(mappedBy = "portfolio", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val transactions: MutableList<Transaction> = mutableListOf(),

    @OneToMany(mappedBy = "portfolio", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val riskMetrics: MutableList<RiskMetricResult> = mutableListOf(),

    @OneToMany(mappedBy = "portfolio", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val snapshots: MutableList<PortfolioSnapshot> = mutableListOf(),

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true
)

enum class InvestmentObjective {
    WEALTH_CREATION, RETIREMENT, EDUCATION, EMERGENCY_FUND, SHORT_TERM_GOAL, INCOME_GENERATION
}
