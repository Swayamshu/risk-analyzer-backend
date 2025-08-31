package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*

@Entity
@Table(name = "portfolios")
data class Portfolio(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val name: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User
)
