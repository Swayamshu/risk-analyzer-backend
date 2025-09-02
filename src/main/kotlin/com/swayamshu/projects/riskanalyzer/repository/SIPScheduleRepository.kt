package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.SIPSchedule
import com.swayamshu.projects.riskanalyzer.entity.SIPStatus
import com.swayamshu.projects.riskanalyzer.entity.SIPFrequency
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime
import java.util.UUID

interface SIPScheduleRepository : JpaRepository<SIPSchedule, UUID> {

    fun findByPortfolioIdAndStatus(portfolioId: UUID, status: SIPStatus): List<SIPSchedule>

    fun findByStatusAndNextExecutionDateLessThanEqual(status: SIPStatus, date: LocalDateTime): List<SIPSchedule>

    @Query("SELECT s FROM SIPSchedule s WHERE s.portfolio.id = :portfolioId ORDER BY s.createdAt DESC")
    fun findByPortfolioIdOrderByCreatedAtDesc(@Param("portfolioId") portfolioId: UUID): List<SIPSchedule>

    fun findByAssetIdAndPortfolioIdAndStatus(assetId: UUID, portfolioId: UUID, status: SIPStatus): List<SIPSchedule>

    @Query("SELECT s FROM SIPSchedule s WHERE s.status = 'ACTIVE' AND s.nextExecutionDate <= :currentDate")
    fun findActiveSIPsDueForExecution(@Param("currentDate") currentDate: LocalDateTime): List<SIPSchedule>

    fun findByFrequencyAndStatus(frequency: SIPFrequency, status: SIPStatus): List<SIPSchedule>

    @Query("SELECT COUNT(s) FROM SIPSchedule s WHERE s.portfolio.id = :portfolioId AND s.status = :status")
    fun countByPortfolioIdAndStatus(@Param("portfolioId") portfolioId: UUID, @Param("status") status: SIPStatus): Long
}
