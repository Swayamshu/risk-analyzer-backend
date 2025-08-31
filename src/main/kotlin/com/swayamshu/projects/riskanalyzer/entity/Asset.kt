package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*

@Entity
@Table(name = "assets")
data class Asset(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val ticker: String,

    @Column(nullable = false)
    val quantity: Double,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id")
    val portfolio: Portfolio
)

