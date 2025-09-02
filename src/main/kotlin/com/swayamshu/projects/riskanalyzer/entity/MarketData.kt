package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(
    name = "market_data",
    indexes = [Index(name = "idx_asset_date", columnList = "asset_id, price_date")]
)
data class MarketData(
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", updatable = false, nullable = false)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    val asset: Asset,

    @Column(name = "price_date", nullable = false)
    val priceDate: LocalDateTime,

    @Column(name = "open_price", precision = 19, scale = 4)
    val openPrice: BigDecimal? = null,

    @Column(name = "high_price", precision = 19, scale = 4)
    val highPrice: BigDecimal? = null,

    @Column(name = "low_price", precision = 19, scale = 4)
    val lowPrice: BigDecimal? = null,

    @Column(name = "close_price", nullable = false, precision = 19, scale = 4)
    val closePrice: BigDecimal,

    @Column(precision = 19, scale = 0)
    val volume: BigDecimal? = null,

    @Column(name = "adjusted_close", precision = 19, scale = 4)
    val adjustedClose: BigDecimal? = null,

    @Column(name = "data_source", length = 50)
    val dataSource: String? = null,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
