package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "assets")
data class Asset(
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", updatable = false, nullable = false)
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, length = 50, unique = true)
    val symbol: String,

    @Column(nullable = false, length = 200)
    val name: String,

    @Column(name = "asset_type", nullable = false)
    @Enumerated(EnumType.STRING)
    val assetType: AssetType,

    @Column(length = 100)
    val sector: String? = null,

    @Column(length = 100)
    val industry: String? = null,

    @Column(length = 50)
    val exchange: String? = null,

    @Column(length = 10)
    val currency: String = "INR",

    @Column(length = 50)
    val isin: String? = null,

    @OneToMany(mappedBy = "asset", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val marketData: MutableList<MarketData> = mutableListOf(),

    @OneToMany(mappedBy = "asset", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val transactions: MutableList<Transaction> = mutableListOf(),

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true
)

enum class AssetType {
    EQUITY, MUTUAL_FUND, ETF, BOND, CRYPTO, GOLD, SILVER, REAL_ESTATE, SIP, INDEX_FUND
}
