package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.PortfolioSnapshot
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime
import java.util.Optional
import java.util.UUID

interface PortfolioSnapshotRepository : JpaRepository<PortfolioSnapshot, UUID> {

    fun findByPortfolioIdOrderBySnapshotDateDesc(portfolioId: UUID): List<PortfolioSnapshot>

    @Query("SELECT ps FROM PortfolioSnapshot ps WHERE ps.portfolio.id = :portfolioId ORDER BY ps.snapshotDate DESC LIMIT 1")
    fun findLatestByPortfolioId(@Param("portfolioId") portfolioId: UUID): Optional<PortfolioSnapshot>

    fun findByPortfolioIdAndSnapshotDateBetweenOrderBySnapshotDateDesc(
        portfolioId: UUID,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): List<PortfolioSnapshot>

    @Query("SELECT ps FROM PortfolioSnapshot ps WHERE ps.portfolio.user.id = :userId ORDER BY ps.snapshotDate DESC")
    fun findByUserIdOrderBySnapshotDateDesc(@Param("userId") userId: UUID): List<PortfolioSnapshot>

    fun existsByPortfolioIdAndSnapshotDate(portfolioId: UUID, snapshotDate: LocalDateTime): Boolean

    @Query("SELECT ps FROM PortfolioSnapshot ps WHERE ps.snapshotDate >= :fromDate ORDER BY ps.snapshotDate DESC")
    fun findAllFromDate(@Param("fromDate") fromDate: LocalDateTime): List<PortfolioSnapshot>
}
