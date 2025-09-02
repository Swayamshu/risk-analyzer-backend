package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.Transaction
import com.swayamshu.projects.riskanalyzer.entity.TransactionType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime
import java.util.UUID

interface TransactionRepository : JpaRepository<Transaction, UUID> {

    fun findByPortfolioIdOrderByTransactionDateDesc(portfolioId: UUID): List<Transaction>

    fun findByPortfolioIdAndTransactionType(portfolioId: UUID, transactionType: TransactionType): List<Transaction>

    @Query("SELECT t FROM Transaction t WHERE t.portfolio.id = :portfolioId AND t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC")
    fun findByPortfolioIdAndDateRange(
        @Param("portfolioId") portfolioId: UUID,
        @Param("startDate") startDate: LocalDateTime,
        @Param("endDate") endDate: LocalDateTime
    ): List<Transaction>

    @Query("SELECT t FROM Transaction t WHERE t.asset.id = :assetId AND t.portfolio.id = :portfolioId ORDER BY t.transactionDate")
    fun findByAssetIdAndPortfolioId(@Param("assetId") assetId: UUID, @Param("portfolioId") portfolioId: UUID): List<Transaction>

    @Query("SELECT SUM(t.quantity) FROM Transaction t WHERE t.asset.id = :assetId AND t.portfolio.id = :portfolioId AND t.transactionType = 'BUY'")
    fun getTotalBuyQuantityForAsset(@Param("assetId") assetId: UUID, @Param("portfolioId") portfolioId: UUID): Double?

    @Query("SELECT SUM(t.quantity) FROM Transaction t WHERE t.asset.id = :assetId AND t.portfolio.id = :portfolioId AND t.transactionType = 'SELL'")
    fun getTotalSellQuantityForAsset(@Param("assetId") assetId: UUID, @Param("portfolioId") portfolioId: UUID): Double?

    fun findBySipScheduleIdOrderByTransactionDateDesc(sipScheduleId: UUID): List<Transaction>

    fun findByIsSipTransactionTrueAndPortfolioId(portfolioId: UUID): List<Transaction>
}
