package com.swayamshu.projects.riskanalyzer.service

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.*

/**
 * Financial calculation utilities for portfolio analytics
 */
object FinancialCalculations {

    /**
     * Calculate CAGR (Compound Annual Growth Rate)
     * Formula: CAGR = (Ending Value / Beginning Value)^(1/n) - 1
     */
    fun calculateCAGR(
        beginningValue: BigDecimal,
        endingValue: BigDecimal,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): BigDecimal {
        if (beginningValue <= BigDecimal.ZERO || endingValue <= BigDecimal.ZERO) {
            return BigDecimal.ZERO
        }

        val daysBetween = ChronoUnit.DAYS.between(startDate, endDate)
        val years = daysBetween.toDouble() / 365.25

        if (years <= 0) {
            return BigDecimal.ZERO
        }

        val ratio = endingValue.divide(beginningValue, 10, RoundingMode.HALF_UP).toDouble()
        val cagr = (ratio.pow(1.0 / years) - 1.0) * 100.0

        return BigDecimal.valueOf(cagr).setScale(4, RoundingMode.HALF_UP)
    }

    /**
     * Calculate XIRR (Extended Internal Rate of Return) using Newton-Raphson method
     * This handles irregular cash flows like SIPs
     */
    fun calculateXIRR(cashFlows: List<CashFlow>, guess: Double = 0.1): BigDecimal {
        if (cashFlows.size < 2) {
            return BigDecimal.ZERO
        }

        var rate = guess
        val maxIterations = 100
        val tolerance = 1e-6

        for (i in 0 until maxIterations) {
            val npv = calculateNPV(cashFlows, rate)
            val derivativeNPV = calculateDerivativeNPV(cashFlows, rate)

            if (abs(derivativeNPV) < tolerance) {
                break
            }

            val newRate = rate - (npv / derivativeNPV)

            if (abs(newRate - rate) < tolerance) {
                rate = newRate
                break
            }

            rate = newRate
        }

        return BigDecimal.valueOf(rate * 100).setScale(4, RoundingMode.HALF_UP)
    }

    /**
     * Calculate Time-Weighted Return
     * Eliminates the effect of cash flows to measure investment performance
     */
    fun calculateTimeWeightedReturn(periodReturns: List<BigDecimal>): BigDecimal {
        if (periodReturns.isEmpty()) {
            return BigDecimal.ZERO
        }

        var cumulativeReturn = BigDecimal.ONE

        periodReturns.forEach { periodReturn ->
            val returnFactor = BigDecimal.ONE + (periodReturn.divide(BigDecimal("100"), 6, RoundingMode.HALF_UP))
            cumulativeReturn = cumulativeReturn.multiply(returnFactor)
        }

        val timeWeightedReturn = (cumulativeReturn - BigDecimal.ONE) * BigDecimal("100")
        return timeWeightedReturn.setScale(4, RoundingMode.HALF_UP)
    }

    /**
     * Calculate Annualized Return
     */
    fun calculateAnnualizedReturn(
        totalReturn: BigDecimal,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): BigDecimal {
        val daysBetween = ChronoUnit.DAYS.between(startDate, endDate)
        val years = daysBetween.toDouble() / 365.25

        if (years <= 0) {
            return BigDecimal.ZERO
        }

        val returnRatio = totalReturn.divide(BigDecimal("100"), 6, RoundingMode.HALF_UP)
        val annualizedReturn = ((BigDecimal.ONE + returnRatio).toDouble().pow(1.0 / years) - 1.0) * 100.0

        return BigDecimal.valueOf(annualizedReturn).setScale(4, RoundingMode.HALF_UP)
    }

    /**
     * Calculate Annualized Volatility (Standard Deviation of Returns)
     */
    fun calculateAnnualizedVolatility(periodicReturns: List<BigDecimal>): BigDecimal {
        if (periodicReturns.size < 2) {
            return BigDecimal.ZERO
        }

        // Convert to double for statistical calculations
        val returns = periodicReturns.map { it.toDouble() }

        // Calculate mean
        val mean = returns.average()

        // Calculate variance
        val variance = returns.map { (it - mean).pow(2) }.average()

        // Calculate standard deviation
        val stdDev = sqrt(variance)

        // Annualize (assuming daily returns, multiply by sqrt(252) for trading days)
        val annualizedVolatility = stdDev * sqrt(252.0)

        return BigDecimal.valueOf(annualizedVolatility).setScale(4, RoundingMode.HALF_UP)
    }

    /**
     * Calculate portfolio returns for different time periods
     */
    fun calculatePeriodicReturns(snapshots: List<PortfolioValueSnapshot>): Map<String, BigDecimal> {
        if (snapshots.size < 2) {
            return emptyMap()
        }

        val sortedSnapshots = snapshots.sortedBy { it.date }
        val latest = sortedSnapshots.last()

        return mapOf(
            "1D" to calculateReturnForPeriod(sortedSnapshots, latest.date.minusDays(1)),
            "1W" to calculateReturnForPeriod(sortedSnapshots, latest.date.minusWeeks(1)),
            "1M" to calculateReturnForPeriod(sortedSnapshots, latest.date.minusMonths(1)),
            "3M" to calculateReturnForPeriod(sortedSnapshots, latest.date.minusMonths(3)),
            "6M" to calculateReturnForPeriod(sortedSnapshots, latest.date.minusMonths(6)),
            "1Y" to calculateReturnForPeriod(sortedSnapshots, latest.date.minusYears(1)),
            "3Y" to calculateReturnForPeriod(sortedSnapshots, latest.date.minusYears(3)),
            "5Y" to calculateReturnForPeriod(sortedSnapshots, latest.date.minusYears(5))
        )
    }

    // Helper functions
    private fun calculateNPV(cashFlows: List<CashFlow>, rate: Double): Double {
        val baseDate = cashFlows.minByOrNull { it.date }?.date ?: return 0.0

        return cashFlows.sumOf { cashFlow ->
            val daysDiff = ChronoUnit.DAYS.between(baseDate, cashFlow.date).toDouble()
            val years = daysDiff / 365.25
            cashFlow.amount.toDouble() / (1 + rate).pow(years)
        }
    }

    private fun calculateDerivativeNPV(cashFlows: List<CashFlow>, rate: Double): Double {
        val baseDate = cashFlows.minByOrNull { it.date }?.date ?: return 0.0

        return cashFlows.sumOf { cashFlow ->
            val daysDiff = ChronoUnit.DAYS.between(baseDate, cashFlow.date).toDouble()
            val years = daysDiff / 365.25
            -years * cashFlow.amount.toDouble() / (1 + rate).pow(years + 1)
        }
    }

    private fun calculateReturnForPeriod(
        snapshots: List<PortfolioValueSnapshot>,
        fromDate: LocalDateTime
    ): BigDecimal {
        val fromSnapshot = snapshots.filter { it.date >= fromDate }.minByOrNull { it.date }
        val toSnapshot = snapshots.maxByOrNull { it.date }

        if (fromSnapshot == null || toSnapshot == null || fromSnapshot.value <= BigDecimal.ZERO) {
            return BigDecimal.ZERO
        }

        val returnPct = ((toSnapshot.value - fromSnapshot.value)
            .divide(fromSnapshot.value, 6, RoundingMode.HALF_UP)) * BigDecimal("100")

        return returnPct.setScale(2, RoundingMode.HALF_UP)
    }
}

/**
 * Data classes for financial calculations
 */
data class CashFlow(
    val date: LocalDateTime,
    val amount: BigDecimal
)

data class PortfolioValueSnapshot(
    val date: LocalDateTime,
    val value: BigDecimal
)
