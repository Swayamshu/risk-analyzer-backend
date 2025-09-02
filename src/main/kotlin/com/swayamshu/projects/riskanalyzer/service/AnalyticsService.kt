package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.entity.Transaction
import com.swayamshu.projects.riskanalyzer.entity.TransactionType
import com.swayamshu.projects.riskanalyzer.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class AnalyticsService(
    private val portfolioRepository: PortfolioRepository,
    private val transactionRepository: TransactionRepository,
    private val assetRepository: AssetRepository,
    private val marketDataRepository: MarketDataRepository,
    private val userRepository: UserRepository,
    private val portfolioSnapshotRepository: PortfolioSnapshotRepository
) {

    fun getPortfolioPerformance(portfolioId: UUID): PortfolioPerformanceResponse {
        val portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        val transactions = transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId)

        // Calculate basic metrics
        val totalInvested = calculateTotalInvested(transactions)
        val currentValue = calculateCurrentValue(transactions)
        val gainLoss = currentValue - totalInvested
        val gainLossPercentage = if (totalInvested > BigDecimal.ZERO) {
            gainLoss.divide(totalInvested, 4, RoundingMode.HALF_UP) * BigDecimal("100")
        } else BigDecimal.ZERO

        // Calculate returns
        val returns = calculateReturns(currentValue, totalInvested, transactions, portfolioId)

        // Generate performance chart data
        val performanceChart = generatePerformanceChart(portfolioId)

        return PortfolioPerformanceResponse(
            portfolioId = portfolioId,
            portfolioName = portfolio.name,
            currentValue = currentValue,
            totalInvested = totalInvested,
            gainLoss = gainLoss,
            gainLossPercentage = gainLossPercentage,
            returns = returns,
            performanceChart = performanceChart
        )
    }

    fun getPortfolioAnalytics(portfolioId: UUID): PortfolioAnalyticsResponse {
        portfolioRepository.findById(portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: $portfolioId") }

        val transactions = transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId)

        val totalValue = calculateCurrentValue(transactions)
        val totalInvested = calculateTotalInvested(transactions)
        val returns = calculateReturns(totalValue, totalInvested, transactions, portfolioId)

        val assetAllocations = calculateAssetAllocations(transactions, totalValue)
        val sectorAllocations = calculateSectorAllocations(assetAllocations)
        val topPerformers = getTopPerformers(assetAllocations)
        val bottomPerformers = getBottomPerformers(assetAllocations)
        val diversificationMetrics = calculateDiversificationMetrics(assetAllocations)

        return PortfolioAnalyticsResponse(
            portfolioId = portfolioId,
            analysisDate = LocalDateTime.now(),
            totalValue = totalValue,
            totalInvested = totalInvested,
            returns = returns,
            assetAllocation = assetAllocations,
            sectorAllocation = sectorAllocations,
            topPerformers = topPerformers,
            bottomPerformers = bottomPerformers,
            diversificationMetrics = diversificationMetrics
        )
    }

    fun getUserAnalytics(userId: UUID): UserAnalyticsResponse {
        userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }

        val portfolios = portfolioRepository.findByUserIdAndIsActive(userId)

        var totalInvestment = BigDecimal.ZERO
        var totalCurrentValue = BigDecimal.ZERO
        val portfolioSummaries = mutableListOf<PortfolioSummaryDto>()
        val assetTypeAllocations = mutableMapOf<String, BigDecimal>()

        portfolios.forEach { portfolio ->
            val transactions = transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolio.id)
            val invested = calculateTotalInvested(transactions)
            val currentValue = calculateCurrentValue(transactions)

            totalInvestment += invested
            totalCurrentValue += currentValue

            val gainLossPercentage = if (invested > BigDecimal.ZERO) {
                ((currentValue - invested).divide(invested, 4, RoundingMode.HALF_UP)) * BigDecimal("100")
            } else BigDecimal.ZERO

            portfolioSummaries.add(
                PortfolioSummaryDto(
                    portfolioId = portfolio.id,
                    name = portfolio.name,
                    currentValue = currentValue,
                    gainLossPercentage = gainLossPercentage,
                    riskLevel = "MODERATE" // TODO: Get from latest risk analysis
                )
            )

            // Aggregate asset type allocations
            val assetAllocations = calculateAssetAllocations(transactions, currentValue)
            assetAllocations.forEach { allocation ->
                val asset = assetRepository.findById(allocation.assetId).orElse(null)
                if (asset != null) {
                    val currentAmount = assetTypeAllocations[asset.assetType.name] ?: BigDecimal.ZERO
                    assetTypeAllocations[asset.assetType.name] = currentAmount + allocation.currentValue
                }
            }
        }

        val totalGainLoss = totalCurrentValue - totalInvestment
        val totalGainLossPercentage = if (totalInvestment > BigDecimal.ZERO) {
            totalGainLoss.divide(totalInvestment, 4, RoundingMode.HALF_UP) * BigDecimal("100")
        } else BigDecimal.ZERO

        val overallReturns = ReturnsDto(
            simpleReturn = totalGainLossPercentage,
            cagr = BigDecimal.ZERO, // TODO: Calculate based on time periods
            xirr = BigDecimal.ZERO, // TODO: Calculate XIRR for all SIPs
            timeWeightedReturn = BigDecimal.ZERO, // TODO: Implement time-weighted calculation
            annualizedReturn = BigDecimal.ZERO,
            annualizedVolatility = BigDecimal.ZERO
        )

        val assetTypeAllocationDtos = assetTypeAllocations.map { (type, value) ->
            val weightage = if (totalCurrentValue > BigDecimal.ZERO) {
                value.divide(totalCurrentValue, 4, RoundingMode.HALF_UP) * BigDecimal("100")
            } else BigDecimal.ZERO

            AssetTypeAllocationDto(
                assetType = type,
                value = value,
                weightage = weightage
            )
        }

        return UserAnalyticsResponse(
            userId = userId,
            totalPortfolios = portfolios.size,
            totalInvestment = totalInvestment,
            totalCurrentValue = totalCurrentValue,
            totalGainLoss = totalGainLoss,
            totalGainLossPercentage = totalGainLossPercentage,
            overallReturns = overallReturns,
            portfolioSummaries = portfolioSummaries,
            assetTypeAllocation = assetTypeAllocationDtos,
            monthlyInvestmentTrend = emptyList() // TODO: Calculate monthly trends
        )
    }

    private fun calculateTotalInvested(transactions: List<Transaction>): BigDecimal {
        return transactions
            .filter { it.transactionType == TransactionType.BUY || it.transactionType == TransactionType.SIP_INSTALLMENT }
            .sumOf { it.netAmount }
    }

    private fun calculateCurrentValue(transactions: List<Transaction>): BigDecimal {
        val holdings = mutableMapOf<UUID, BigDecimal>()

        transactions.forEach { transaction ->
            val currentQuantity = holdings[transaction.asset.id] ?: BigDecimal.ZERO
            when (transaction.transactionType) {
                TransactionType.BUY, TransactionType.SIP_INSTALLMENT ->
                    holdings[transaction.asset.id] = currentQuantity + transaction.quantity
                TransactionType.SELL ->
                    holdings[transaction.asset.id] = currentQuantity - transaction.quantity
                else -> {
                    // TODO: Handle other transaction types like dividends, bonuses if needed
                }
            }
        }

        return holdings.entries.sumOf { (assetId, quantity) ->
            val latestPrice = marketDataRepository.findLatestByAssetId(assetId)
                .map { it.closePrice }
                .orElse(BigDecimal.ZERO)
            quantity * latestPrice
        }
    }

    private fun calculateReturns(
        currentValue: BigDecimal,
        totalInvested: BigDecimal,
        transactions: List<Transaction>,
        portfolioId: UUID
    ): ReturnsDto {
        val simpleReturn = if (totalInvested > BigDecimal.ZERO) {
            ((currentValue - totalInvested).divide(totalInvested, 4, RoundingMode.HALF_UP)) * BigDecimal("100")
        } else BigDecimal.ZERO

        // Get date range for calculations
        val sortedTransactions = transactions.sortedBy { it.transactionDate }
        if (sortedTransactions.isEmpty()) {
            return ReturnsDto(
                simpleReturn = simpleReturn,
                cagr = BigDecimal.ZERO,
                xirr = BigDecimal.ZERO,
                timeWeightedReturn = BigDecimal.ZERO,
                annualizedReturn = BigDecimal.ZERO,
                annualizedVolatility = BigDecimal.ZERO
            )
        }

        val startDate = sortedTransactions.first().transactionDate
        val endDate = LocalDateTime.now()

        // Calculate CAGR
        val cagr = if (totalInvested > BigDecimal.ZERO) {
            FinancialCalculations.calculateCAGR(totalInvested, currentValue, startDate, endDate)
        } else BigDecimal.ZERO

        // Calculate XIRR for cash flows
        val cashFlows = transactions.map { transaction ->
            val amount = when (transaction.transactionType) {
                TransactionType.BUY, TransactionType.SIP_INSTALLMENT -> -transaction.netAmount // Outflow
                TransactionType.SELL -> transaction.netAmount // Inflow
                else -> BigDecimal.ZERO
            }
            CashFlow(transaction.transactionDate, amount)
        }.toMutableList()

        // Add current portfolio value as final cash flow
        cashFlows.add(CashFlow(endDate, currentValue))

        val xirr = if (cashFlows.size >= 2) {
            FinancialCalculations.calculateXIRR(cashFlows)
        } else BigDecimal.ZERO

        // Calculate time-weighted return using portfolio snapshots
        val snapshots = portfolioSnapshotRepository.findByPortfolioIdOrderBySnapshotDateDesc(portfolioId)
        val periodReturns = calculatePeriodReturns(snapshots)
        val timeWeightedReturn = FinancialCalculations.calculateTimeWeightedReturn(periodReturns)

        // Calculate annualized return
        val annualizedReturn = FinancialCalculations.calculateAnnualizedReturn(simpleReturn, startDate, endDate)

        // Calculate annualized volatility
        val annualizedVolatility = if (periodReturns.size >= 2) {
            FinancialCalculations.calculateAnnualizedVolatility(periodReturns)
        } else BigDecimal.ZERO

        return ReturnsDto(
            simpleReturn = simpleReturn,
            cagr = cagr,
            xirr = xirr,
            timeWeightedReturn = timeWeightedReturn,
            annualizedReturn = annualizedReturn,
            annualizedVolatility = annualizedVolatility
        )
    }

    private fun calculatePeriodReturns(snapshots: List<com.swayamshu.projects.riskanalyzer.entity.PortfolioSnapshot>): List<BigDecimal> {
        if (snapshots.size < 2) return emptyList()

        val sortedSnapshots = snapshots.sortedBy { it.snapshotDate }
        val returns = mutableListOf<BigDecimal>()

        for (i in 1 until sortedSnapshots.size) {
            val previousValue = sortedSnapshots[i - 1].totalValue
            val currentValue = sortedSnapshots[i].totalValue

            if (previousValue > BigDecimal.ZERO) {
                val periodReturn = ((currentValue - previousValue)
                    .divide(previousValue, 6, RoundingMode.HALF_UP)) * BigDecimal("100")
                returns.add(periodReturn)
            }
        }

        return returns
    }

    private fun calculateAssetAllocations(
        transactions: List<Transaction>,
        totalValue: BigDecimal
    ): List<AssetAllocationDto> {
        val holdings = mutableMapOf<UUID, BigDecimal>()
        val averagePrices = mutableMapOf<UUID, BigDecimal>()
        val totalInvested = mutableMapOf<UUID, BigDecimal>()

        transactions.forEach { transaction ->
            val assetId = transaction.asset.id
            val currentQuantity = holdings[assetId] ?: BigDecimal.ZERO
            val currentInvestment = totalInvested[assetId] ?: BigDecimal.ZERO

            when (transaction.transactionType) {
                TransactionType.BUY, TransactionType.SIP_INSTALLMENT -> {
                    holdings[assetId] = currentQuantity + transaction.quantity
                    totalInvested[assetId] = currentInvestment + transaction.totalAmount

                    // Calculate weighted average price
                    val totalShares = holdings[assetId]!!
                    if (totalShares > BigDecimal.ZERO) {
                        averagePrices[assetId] = totalInvested[assetId]!!.divide(totalShares, 4, RoundingMode.HALF_UP)
                    }
                }
                TransactionType.SELL -> {
                    holdings[assetId] = currentQuantity - transaction.quantity
                    // Proportionally reduce invested amount
                    if (currentQuantity > BigDecimal.ZERO) {
                        val sellRatio = transaction.quantity.divide(currentQuantity, 4, RoundingMode.HALF_UP)
                        totalInvested[assetId] = currentInvestment - (currentInvestment * sellRatio)
                    }
                }
                else -> {} // Handle other transaction types
            }
        }

        return holdings.entries.mapNotNull { (assetId, quantity) ->
            if (quantity > BigDecimal.ZERO) {
                val asset = assetRepository.findById(assetId).orElse(null)
                val latestPrice = marketDataRepository.findLatestByAssetId(assetId)
                    .map { it.closePrice }
                    .orElse(BigDecimal.ZERO)

                if (asset != null) {
                    val currentValue = quantity * latestPrice
                    val invested = totalInvested[assetId] ?: BigDecimal.ZERO
                    val gainLoss = currentValue - invested
                    val gainLossPercentage = if (invested > BigDecimal.ZERO) {
                        gainLoss.divide(invested, 4, RoundingMode.HALF_UP) * BigDecimal("100")
                    } else BigDecimal.ZERO
                    val weightage = if (totalValue > BigDecimal.ZERO) {
                        currentValue.divide(totalValue, 4, RoundingMode.HALF_UP) * BigDecimal("100")
                    } else BigDecimal.ZERO

                    AssetAllocationDto(
                        assetId = assetId,
                        symbol = asset.symbol,
                        name = asset.name,
                        quantity = quantity,
                        currentPrice = latestPrice,
                        currentValue = currentValue,
                        weightage = weightage,
                        gainLoss = gainLoss,
                        gainLossPercentage = gainLossPercentage
                    )
                } else null
            } else null
        }
    }

    private fun calculateSectorAllocations(assetAllocations: List<AssetAllocationDto>): List<SectorAllocationDto> {
        val sectorMap = mutableMapOf<String, BigDecimal>()
        val totalValue = assetAllocations.sumOf { it.currentValue }

        assetAllocations.forEach { allocation ->
            val asset = assetRepository.findById(allocation.assetId).orElse(null)
            val sector = asset?.sector ?: "Unknown"
            val currentValue = sectorMap[sector] ?: BigDecimal.ZERO
            sectorMap[sector] = currentValue + allocation.currentValue
        }

        return sectorMap.map { (sector, value) ->
            val weightage = if (totalValue > BigDecimal.ZERO) {
                value.divide(totalValue, 4, RoundingMode.HALF_UP) * BigDecimal("100")
            } else BigDecimal.ZERO

            SectorAllocationDto(
                sector = sector,
                value = value,
                weightage = weightage
            )
        }
    }

    private fun getTopPerformers(assetAllocations: List<AssetAllocationDto>, count: Int = 5): List<AssetPerformanceResponse> {
        return assetAllocations
            .sortedByDescending { it.gainLossPercentage }
            .take(count)
            .map { mapToAssetPerformanceResponse(it) }
    }

    private fun getBottomPerformers(assetAllocations: List<AssetAllocationDto>, count: Int = 3): List<AssetPerformanceResponse> {
        return assetAllocations
            .sortedBy { it.gainLossPercentage }
            .take(count)
            .map { mapToAssetPerformanceResponse(it) }
    }

    private fun mapToAssetPerformanceResponse(allocation: AssetAllocationDto): AssetPerformanceResponse {
        val averageBuyPrice = if (allocation.quantity > BigDecimal.ZERO) {
            // This is an approximation - would need transaction history for exact calculation
            allocation.currentValue.divide(allocation.quantity, 4, RoundingMode.HALF_UP) -
            (allocation.gainLoss.divide(allocation.quantity, 4, RoundingMode.HALF_UP))
        } else BigDecimal.ZERO

        return AssetPerformanceResponse(
            assetId = allocation.assetId,
            symbol = allocation.symbol,
            name = allocation.name,
            quantity = allocation.quantity,
            averageBuyPrice = averageBuyPrice,
            currentPrice = allocation.currentPrice,
            currentValue = allocation.currentValue,
            totalInvested = allocation.currentValue - allocation.gainLoss,
            gainLoss = allocation.gainLoss,
            gainLossPercentage = allocation.gainLossPercentage,
            weightInPortfolio = allocation.weightage
        )
    }

    private fun calculateDiversificationMetrics(assetAllocations: List<AssetAllocationDto>): DiversificationMetricsDto {
        val numberOfAssets = assetAllocations.size

        // Calculate Herfindahl Index for concentration
        val herfindahlIndex = assetAllocations.sumOf { allocation ->
            val weight = allocation.weightage.divide(BigDecimal("100"), 4, RoundingMode.HALF_UP)
            weight * weight
        }

        // Calculate sector concentration
        val sectorConcentration = mutableMapOf<String, BigDecimal>()
        assetAllocations.forEach { allocation ->
            val asset = assetRepository.findById(allocation.assetId).orElse(null)
            val sector = asset?.sector ?: "Unknown"
            val currentWeight = sectorConcentration[sector] ?: BigDecimal.ZERO
            sectorConcentration[sector] = currentWeight + allocation.weightage
        }

        return DiversificationMetricsDto(
            numberOfAssets = numberOfAssets,
            herfindahlIndex = herfindahlIndex,
            diversificationRatio = BigDecimal.ONE.subtract(herfindahlIndex), // Simple diversification measure
            concentrationRisk = herfindahlIndex * BigDecimal("100"),
            sectorConcentration = sectorConcentration
        )
    }

    private fun generatePerformanceChart(portfolioId: UUID): List<PerformanceDataPointDto> {
        val snapshots = portfolioSnapshotRepository.findByPortfolioIdOrderBySnapshotDateDesc(portfolioId)

        return snapshots.map { snapshot ->
            PerformanceDataPointDto(
                date = snapshot.snapshotDate,
                portfolioValue = snapshot.totalValue,
                returnPercentage = snapshot.totalReturnPercentage
            )
        }
    }
}
