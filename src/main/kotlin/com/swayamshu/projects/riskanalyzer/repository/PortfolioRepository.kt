package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.Portfolio
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional
import java.util.UUID

interface PortfolioRepository : JpaRepository<Portfolio, UUID> {

    fun findByUserIdAndIsActive(userId: UUID, isActive: Boolean = true): List<Portfolio>

    @Query("SELECT p FROM Portfolio p JOIN FETCH p.transactions WHERE p.id = :portfolioId AND p.isActive = true")
    fun findByIdWithTransactions(@Param("portfolioId") portfolioId: UUID): Optional<Portfolio>

    @Query("SELECT p FROM Portfolio p JOIN FETCH p.riskMetrics WHERE p.id = :portfolioId AND p.isActive = true")
    fun findByIdWithRiskMetrics(@Param("portfolioId") portfolioId: UUID): Optional<Portfolio>

    @Query("SELECT p FROM Portfolio p WHERE p.user.id = :userId AND p.name = :name AND p.isActive = true")
    fun findByUserIdAndName(@Param("userId") userId: UUID, @Param("name") name: String): Optional<Portfolio>

    fun existsByUserIdAndNameAndIsActive(userId: UUID, name: String, isActive: Boolean = true): Boolean
}
