package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(
    name = "portfolio_snapshots",
    indexes = [Index(name = "idx_portfolio_date", columnList = "portfolio_id, snapshot_date")]
)
data class PortfolioSnapshot(
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", updatable = false, nullable = false)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    val portfolio: Portfolio,

    @Column(name = "snapshot_date", nullable = false)
    val snapshotDate: LocalDateTime,

    @Column(name = "total_value", nullable = false, precision = 19, scale = 2)
    val totalValue: BigDecimal,

    @Column(name = "total_invested", nullable = false, precision = 19, scale = 2)
    val totalInvested: BigDecimal,

    @Column(name = "unrealized_gain_loss", nullable = false, precision = 19, scale = 2)
    val unrealizedGainLoss: BigDecimal,

    @Column(name = "realized_gain_loss", nullable = false, precision = 19, scale = 2)
    val realizedGainLoss: BigDecimal,

    @Column(name = "total_return_percentage", nullable = false, precision = 7, scale = 4)
    val totalReturnPercentage: BigDecimal,

    @Column(name = "number_of_assets", nullable = false)
    val numberOfAssets: Int,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
