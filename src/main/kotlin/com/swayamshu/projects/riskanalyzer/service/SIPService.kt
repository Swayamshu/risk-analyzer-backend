package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.entity.*
import com.swayamshu.projects.riskanalyzer.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class SIPService(
    private val sipScheduleRepository: SIPScheduleRepository,
    private val portfolioRepository: PortfolioRepository,
    private val assetRepository: AssetRepository,
    private val transactionRepository: TransactionRepository
) {

    fun createSIP(request: CreateSIPRequest): SIPResponse {
        val portfolio = portfolioRepository.findById(request.portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: ${request.portfolioId}") }

        val asset = assetRepository.findById(request.assetId)
            .orElseThrow { IllegalArgumentException("Asset not found with id: ${request.assetId}") }

        val sipSchedule = SIPSchedule(
            portfolio = portfolio,
            asset = asset,
            sipAmount = request.sipAmount,
            frequency = request.frequency,
            startDate = request.startDate,
            endDate = request.endDate,
            nextExecutionDate = request.startDate,
            totalInstallments = request.totalInstallments
        )

        val savedSIP = sipScheduleRepository.save(sipSchedule)
        return mapToSIPResponse(savedSIP)
    }

    fun getSIPById(sipId: UUID): SIPResponse {
        val sip = sipScheduleRepository.findById(sipId)
            .orElseThrow { IllegalArgumentException("SIP not found with id: $sipId") }

        return mapToSIPResponse(sip)
    }

    fun getSIPsByPortfolio(portfolioId: UUID): List<SIPResponse> {
        return sipScheduleRepository.findByPortfolioIdOrderByCreatedAtDesc(portfolioId)
            .map { mapToSIPResponse(it) }
    }

    fun getActiveSIPs(portfolioId: UUID): List<SIPResponse> {
        return sipScheduleRepository.findByPortfolioIdAndStatus(portfolioId, SIPStatus.ACTIVE)
            .map { mapToSIPResponse(it) }
    }

    fun updateSIP(sipId: UUID, request: UpdateSIPRequest): SIPResponse {
        val existingSIP = sipScheduleRepository.findById(sipId)
            .orElseThrow { IllegalArgumentException("SIP not found with id: $sipId") }

        val updatedSIP = existingSIP.copy(
            sipAmount = request.sipAmount ?: existingSIP.sipAmount,
            frequency = request.frequency ?: existingSIP.frequency,
            endDate = request.endDate ?: existingSIP.endDate,
            status = request.status ?: existingSIP.status
        )

        val savedSIP = sipScheduleRepository.save(updatedSIP)
        return mapToSIPResponse(savedSIP)
    }

    fun pauseSIP(sipId: UUID): SIPResponse {
        val sip = sipScheduleRepository.findById(sipId)
            .orElseThrow { IllegalArgumentException("SIP not found with id: $sipId") }

        val pausedSIP = sip.copy(status = SIPStatus.PAUSED)
        val savedSIP = sipScheduleRepository.save(pausedSIP)
        return mapToSIPResponse(savedSIP)
    }

    fun resumeSIP(sipId: UUID): SIPResponse {
        val sip = sipScheduleRepository.findById(sipId)
            .orElseThrow { IllegalArgumentException("SIP not found with id: $sipId") }

        val resumedSIP = sip.copy(status = SIPStatus.ACTIVE)
        val savedSIP = sipScheduleRepository.save(resumedSIP)
        return mapToSIPResponse(savedSIP)
    }

    fun cancelSIP(sipId: UUID): SIPResponse {
        val sip = sipScheduleRepository.findById(sipId)
            .orElseThrow { IllegalArgumentException("SIP not found with id: $sipId") }

        val cancelledSIP = sip.copy(status = SIPStatus.CANCELLED)
        val savedSIP = sipScheduleRepository.save(cancelledSIP)
        return mapToSIPResponse(savedSIP)
    }

    fun getSIPSummary(portfolioId: UUID): SIPSummaryResponse {
        val activeSIPs = sipScheduleRepository.findByPortfolioIdAndStatus(portfolioId, SIPStatus.ACTIVE)

        val totalMonthlySIPAmount = activeSIPs
            .filter { it.frequency == SIPFrequency.MONTHLY }
            .sumOf { it.sipAmount }

        val sipTransactions = transactionRepository.findByIsSipTransactionTrueAndPortfolioId(portfolioId)
        val totalSIPInvested = sipTransactions.sumOf { it.netAmount }

        // TODO: Calculate current value and gain/loss from market data
        val totalSIPValue = BigDecimal.ZERO // Placeholder
        val totalSIPGainLoss = totalSIPValue - totalSIPInvested

        val nextExecutionDate = activeSIPs
            .minByOrNull { it.nextExecutionDate }
            ?.nextExecutionDate

        return SIPSummaryResponse(
            portfolioId = portfolioId,
            totalActiveSIPs = activeSIPs.size,
            totalMonthlySIPAmount = totalMonthlySIPAmount,
            totalSIPInvested = totalSIPInvested,
            totalSIPValue = totalSIPValue,
            totalSIPGainLoss = totalSIPGainLoss,
            nextExecutionDate = nextExecutionDate
        )
    }

    fun getSIPsDueForExecution(): List<SIPResponse> {
        return sipScheduleRepository.findActiveSIPsDueForExecution(LocalDateTime.now())
            .map { mapToSIPResponse(it) }
    }

    fun executeSIP(sipId: UUID, currentPrice: BigDecimal): TransactionResponse {
        val sip = sipScheduleRepository.findById(sipId)
            .orElseThrow { IllegalArgumentException("SIP not found with id: $sipId") }

        if (sip.status != SIPStatus.ACTIVE) {
            throw IllegalArgumentException("SIP is not active")
        }

        val quantity = sip.sipAmount.divide(currentPrice, 8, BigDecimal.ROUND_HALF_UP)

        val transaction = Transaction(
            portfolio = sip.portfolio,
            asset = sip.asset,
            transactionType = TransactionType.SIP_INSTALLMENT,
            quantity = quantity,
            pricePerUnit = currentPrice,
            totalAmount = sip.sipAmount,
            transactionDate = LocalDateTime.now(),
            netAmount = sip.sipAmount,
            sipSchedule = sip,
            isSipTransaction = true
        )

        val savedTransaction = transactionRepository.save(transaction)

        // Update SIP schedule
        val nextExecutionDate = calculateNextExecutionDate(sip.nextExecutionDate, sip.frequency)
        val updatedCompletedInstallments = sip.completedInstallments + 1

        val updatedSIP = sip.copy(
            nextExecutionDate = nextExecutionDate,
            completedInstallments = updatedCompletedInstallments,
            status = if (sip.totalInstallments != null && updatedCompletedInstallments >= sip.totalInstallments)
                     SIPStatus.COMPLETED else sip.status
        )

        sipScheduleRepository.save(updatedSIP)

        return TransactionResponse(
            id = savedTransaction.id,
            portfolioId = savedTransaction.portfolio.id,
            portfolioName = savedTransaction.portfolio.name,
            assetId = savedTransaction.asset.id,
            assetSymbol = savedTransaction.asset.symbol,
            assetName = savedTransaction.asset.name,
            transactionType = savedTransaction.transactionType,
            quantity = savedTransaction.quantity,
            pricePerUnit = savedTransaction.pricePerUnit,
            totalAmount = savedTransaction.totalAmount,
            netAmount = savedTransaction.netAmount,
            transactionDate = savedTransaction.transactionDate,
            brokerageFee = savedTransaction.brokerageFee,
            taxes = savedTransaction.taxes,
            otherCharges = savedTransaction.otherCharges,
            notes = savedTransaction.notes,
            isSipTransaction = savedTransaction.isSipTransaction,
            createdAt = savedTransaction.createdAt
        )
    }

    private fun calculateNextExecutionDate(currentDate: LocalDateTime, frequency: SIPFrequency): LocalDateTime {
        return when (frequency) {
            SIPFrequency.WEEKLY -> currentDate.plusWeeks(1)
            SIPFrequency.MONTHLY -> currentDate.plusMonths(1)
            SIPFrequency.QUARTERLY -> currentDate.plusMonths(3)
        }
    }

    private fun mapToSIPResponse(sip: SIPSchedule): SIPResponse {
        val sipTransactions = transactionRepository.findBySipScheduleIdOrderByTransactionDateDesc(sip.id)
        val totalInvested = sipTransactions.sumOf { it.netAmount }

        // TODO: Calculate current value from market data
        val currentValue = BigDecimal.ZERO // Placeholder
        val gainLoss = currentValue - totalInvested

        return SIPResponse(
            id = sip.id,
            portfolioId = sip.portfolio.id,
            portfolioName = sip.portfolio.name,
            assetId = sip.asset.id,
            assetSymbol = sip.asset.symbol,
            assetName = sip.asset.name,
            sipAmount = sip.sipAmount,
            frequency = sip.frequency,
            startDate = sip.startDate,
            endDate = sip.endDate,
            nextExecutionDate = sip.nextExecutionDate,
            totalInstallments = sip.totalInstallments,
            completedInstallments = sip.completedInstallments,
            status = sip.status,
            totalInvested = totalInvested,
            currentValue = currentValue,
            gainLoss = gainLoss,
            createdAt = sip.createdAt
        )
    }
}
