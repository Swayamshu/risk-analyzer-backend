package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "sip_schedules")
data class SIPSchedule(
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", updatable = false, nullable = false)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    val portfolio: Portfolio,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    val asset: Asset,

    @Column(name = "sip_amount", nullable = false, precision = 19, scale = 2)
    val sipAmount: BigDecimal,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val frequency: SIPFrequency,

    @Column(name = "start_date", nullable = false)
    val startDate: LocalDateTime,

    @Column(name = "end_date")
    val endDate: LocalDateTime? = null,

    @Column(name = "next_execution_date", nullable = false)
    val nextExecutionDate: LocalDateTime,

    @Column(name = "total_installments")
    val totalInstallments: Int? = null,

    @Column(name = "completed_installments", nullable = false)
    val completedInstallments: Int = 0,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val status: SIPStatus = SIPStatus.ACTIVE,

    @OneToMany(mappedBy = "sipSchedule", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val transactions: MutableList<Transaction> = mutableListOf(),

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class SIPFrequency {
    WEEKLY, MONTHLY, QUARTERLY
}

enum class SIPStatus {
    ACTIVE, PAUSED, COMPLETED, CANCELLED
}
