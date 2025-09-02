package com.swayamshu.projects.riskanalyzer.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "transactions")
data class Transaction(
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

    @Column(name = "transaction_type", nullable = false)
    @Enumerated(EnumType.STRING)
    val transactionType: TransactionType,

    @Column(nullable = false, precision = 19, scale = 8)
    val quantity: BigDecimal,

    @Column(name = "price_per_unit", nullable = false, precision = 19, scale = 4)
    val pricePerUnit: BigDecimal,

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    val totalAmount: BigDecimal,

    @Column(name = "transaction_date", nullable = false)
    val transactionDate: LocalDateTime,

    @Column(name = "brokerage_fee", precision = 19, scale = 2)
    val brokerageFee: BigDecimal = BigDecimal.ZERO,

    @Column(precision = 19, scale = 2)
    val taxes: BigDecimal = BigDecimal.ZERO,

    @Column(name = "other_charges", precision = 19, scale = 2)
    val otherCharges: BigDecimal = BigDecimal.ZERO,

    @Column(name = "net_amount", nullable = false, precision = 19, scale = 2)
    val netAmount: BigDecimal,

    @Column(length = 500)
    val notes: String? = null,

    // SIP specific fields
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sip_schedule_id")
    val sipSchedule: SIPSchedule? = null,

    @Column(name = "is_sip_transaction")
    val isSipTransaction: Boolean = false,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class TransactionType {
    BUY, SELL, DIVIDEND, BONUS, SPLIT, SIP_INSTALLMENT, SWITCH_IN, SWITCH_OUT
}
