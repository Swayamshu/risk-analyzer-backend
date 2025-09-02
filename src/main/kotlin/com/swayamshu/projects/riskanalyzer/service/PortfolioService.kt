package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.entity.Portfolio
import com.swayamshu.projects.riskanalyzer.repository.PortfolioRepository
import com.swayamshu.projects.riskanalyzer.repository.UserRepository
import com.swayamshu.projects.riskanalyzer.repository.TransactionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
@Transactional
class PortfolioService(
    private val portfolioRepository: PortfolioRepository,
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository
) {

    fun createPortfolio(request: CreatePortfolioRequest): PortfolioResponse {
        val user = userRepository.findById(request.userId)
            .orElseThrow { IllegalArgumentException("User not found with id: ${request.userId}") }

        // Check if portfolio name already exists for this user
        if (portfolioRepository.existsByUserIdAndNameAndIsActive(request.userId, request.name)) {
            throw IllegalArgumentException("Portfolio with name '${request.name}' already exists for this user")
        }

        val portfolio = Portfolio(
            name = request.name,
            description = request.description,
            user = user,
            targetAmount = request.targetAmount,
            targetDate = request.targetDate,
            investmentObjective = request.investmentObjective
        )

        val savedPortfolio = portfolioRepository.save(portfolio)
        return mapToPortfolioResponse(savedPortfolio)
    }

    fun getPortfolioById(portfolioId: UUID): PortfolioResponse {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        return mapToPortfolioResponse(portfolio)
    }

    fun getPortfoliosByUserId(userId: UUID): List<PortfolioResponse> {
        return portfolioRepository.findByUserIdAndIsActive(userId)
            .map { mapToPortfolioResponse(it) }
    }

    fun updatePortfolio(portfolioId: UUID, request: UpdatePortfolioRequest): PortfolioResponse {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        val updatedPortfolio = portfolio.copy(
            name = request.name ?: portfolio.name,
            description = request.description ?: portfolio.description,
            targetAmount = request.targetAmount ?: portfolio.targetAmount,
            targetDate = request.targetDate ?: portfolio.targetDate,
            investmentObjective = request.investmentObjective ?: portfolio.investmentObjective
        )

        val savedPortfolio = portfolioRepository.save(updatedPortfolio)
        return mapToPortfolioResponse(savedPortfolio)
    }

    fun deletePortfolio(portfolioId: UUID) {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        val deactivatedPortfolio = portfolio.copy(isActive = false)
        portfolioRepository.save(deactivatedPortfolio)
    }

    fun getPortfolioComposition(portfolioId: UUID): PortfolioCompositionResponse {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        val transactions = transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId)

        // TODO: Calculate actual portfolio composition from transactions
        return PortfolioCompositionResponse(
            portfolioId = portfolio.id,
            portfolioName = portfolio.name,
            totalValue = BigDecimal.ZERO, // Placeholder
            assetAllocations = emptyList(), // TODO: Calculate from transactions
            sectorAllocations = emptyList(), // TODO: Calculate from asset sectors
            assetTypeAllocations = emptyList() // TODO: Calculate from asset types
        )
    }

    fun getAllPortfolios(): List<PortfolioResponse> {
        return portfolioRepository.findAll()
            .filter { it.isActive }
            .map { mapToPortfolioResponse(it) }
    }

    private fun mapToPortfolioResponse(portfolio: Portfolio): PortfolioResponse {
        // TODO: Calculate actual financial metrics from transactions
        return PortfolioResponse(
            id = portfolio.id,
            name = portfolio.name,
            description = portfolio.description,
            userId = portfolio.user.id,
            targetAmount = portfolio.targetAmount,
            targetDate = portfolio.targetDate,
            investmentObjective = portfolio.investmentObjective,
            createdAt = portfolio.createdAt,
            currentValue = BigDecimal.ZERO, // TODO: Calculate from current market prices
            totalInvested = BigDecimal.ZERO, // TODO: Calculate from transactions
            gainLoss = BigDecimal.ZERO, // TODO: Calculate current value - total invested
            gainLossPercentage = BigDecimal.ZERO, // TODO: Calculate percentage
            numberOfAssets = portfolio.transactions.map { it.asset.id }.distinct().size
        )
    }
}
