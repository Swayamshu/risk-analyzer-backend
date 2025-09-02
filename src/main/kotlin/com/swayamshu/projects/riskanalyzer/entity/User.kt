package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", updatable = false, nullable = false)
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, length = 100)
    val name: String,

    @Column(nullable = false, unique = true, length = 255)
    val email: String,

    @Column(name = "phone_number", length = 20)
    val phoneNumber: String? = null,

    @Column(name = "date_of_birth")
    val dateOfBirth: LocalDateTime? = null,

    @Column(name = "risk_tolerance")
    @Enumerated(EnumType.STRING)
    val riskTolerance: RiskTolerance = RiskTolerance.MODERATE,

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val portfolios: MutableList<Portfolio> = mutableListOf(),

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true
)

enum class RiskTolerance {
    CONSERVATIVE, MODERATE, AGGRESSIVE
}
