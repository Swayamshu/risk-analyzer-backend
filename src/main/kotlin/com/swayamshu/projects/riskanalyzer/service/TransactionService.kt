package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.entity.Transaction
import com.swayamshu.projects.riskanalyzer.entity.TransactionType
import com.swayamshu.projects.riskanalyzer.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class TransactionService(
    private val transactionRepository: TransactionRepository,
    private val portfolioRepository: PortfolioRepository,
    private val assetRepository: AssetRepository,
    private val sipScheduleRepository: SIPScheduleRepository
) {

    fun createTransaction(request: CreateTransactionRequest): TransactionResponse {
        val portfolio = portfolioRepository.findById(request.portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: ${request.portfolioId}") }

        val asset = assetRepository.findById(request.assetId)
            .orElseThrow { IllegalArgumentException("Asset not found with id: ${request.assetId}") }

        val totalAmount = request.quantity * request.pricePerUnit
        val netAmount = totalAmount + request.brokerageFee + request.taxes + request.otherCharges

        val transaction = Transaction(
            portfolio = portfolio,
            asset = asset,
            transactionType = request.transactionType,
            quantity = request.quantity,
            pricePerUnit = request.pricePerUnit,
            totalAmount = totalAmount,
            transactionDate = request.transactionDate,
            brokerageFee = request.brokerageFee,
            taxes = request.taxes,
            otherCharges = request.otherCharges,
            netAmount = netAmount,
            notes = request.notes
        )

        val savedTransaction = transactionRepository.save(transaction)
        return mapToTransactionResponse(savedTransaction)
    }

    fun getTransactionById(transactionId: UUID): TransactionResponse {
        val transaction = transactionRepository.findById(transactionId)
            .orElseThrow { IllegalArgumentException("Transaction not found with id: $transactionId") }

        return mapToTransactionResponse(transaction)
    }

    fun getTransactionsByPortfolio(portfolioId: UUID): List<TransactionResponse> {
        return transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId)
            .map { mapToTransactionResponse(it) }
    }

    fun getTransactionsByDateRange(
        portfolioId: UUID,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): List<TransactionResponse> {
        return transactionRepository.findByPortfolioIdAndDateRange(portfolioId, startDate, endDate)
            .map { mapToTransactionResponse(it) }
    }

    fun getTransactionsByType(portfolioId: UUID, transactionType: TransactionType): List<TransactionResponse> {
        return transactionRepository.findByPortfolioIdAndTransactionType(portfolioId, transactionType)
            .map { mapToTransactionResponse(it) }
    }

    fun getTransactionSummary(portfolioId: UUID): TransactionSummaryResponse {
        val transactions = transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId)

        val totalInvested = transactions
            .filter { it.transactionType == TransactionType.BUY || it.transactionType == TransactionType.SIP_INSTALLMENT }
            .sumOf { it.netAmount }

        val totalRedeemed = transactions
            .filter { it.transactionType == TransactionType.SELL }
            .sumOf { it.netAmount }

        val totalBrokerageFees = transactions.sumOf { it.brokerageFee }
        val totalTaxes = transactions.sumOf { it.taxes }

        val dateRange = if (transactions.isNotEmpty()) {
            DateRangeDto(
                startDate = transactions.last().transactionDate,
                endDate = transactions.first().transactionDate
            )
        } else {
            DateRangeDto(LocalDateTime.now(), LocalDateTime.now())
        }

        return TransactionSummaryResponse(
            portfolioId = portfolioId,
            totalTransactions = transactions.size,
            totalInvested = totalInvested,
            totalRedeemed = totalRedeemed,
            netInvestment = totalInvested - totalRedeemed,
            totalBrokerageFees = totalBrokerageFees,
            totalTaxes = totalTaxes,
            dateRange = dateRange
        )
    }

    fun getAssetTransactions(portfolioId: UUID, assetId: UUID): List<TransactionResponse> {
        return transactionRepository.findByAssetIdAndPortfolioId(assetId, portfolioId)
            .map { mapToTransactionResponse(it) }
    }

    fun updateTransaction(transactionId: UUID, request: CreateTransactionRequest): TransactionResponse {
        val existingTransaction = transactionRepository.findById(transactionId)
            .orElseThrow { IllegalArgumentException("Transaction not found with id: $transactionId") }

        val portfolio = portfolioRepository.findById(request.portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found with id: ${request.portfolioId}") }

        val asset = assetRepository.findById(request.assetId)
            .orElseThrow { IllegalArgumentException("Asset not found with id: ${request.assetId}") }

        val totalAmount = request.quantity * request.pricePerUnit
        val netAmount = totalAmount + request.brokerageFee + request.taxes + request.otherCharges

        val updatedTransaction = existingTransaction.copy(
            portfolio = portfolio,
            asset = asset,
            transactionType = request.transactionType,
            quantity = request.quantity,
            pricePerUnit = request.pricePerUnit,
            totalAmount = totalAmount,
            transactionDate = request.transactionDate,
            brokerageFee = request.brokerageFee,
            taxes = request.taxes,
            otherCharges = request.otherCharges,
            netAmount = netAmount,
            notes = request.notes
        )

        val savedTransaction = transactionRepository.save(updatedTransaction)
        return mapToTransactionResponse(savedTransaction)
    }

    fun deleteTransaction(transactionId: UUID) {
        val transaction = transactionRepository.findById(transactionId)
            .orElseThrow { IllegalArgumentException("Transaction not found with id: $transactionId") }

        transactionRepository.delete(transaction)
    }

    private fun mapToTransactionResponse(transaction: Transaction): TransactionResponse {
        return TransactionResponse(
            id = transaction.id,
            portfolioId = transaction.portfolio.id,
            portfolioName = transaction.portfolio.name,
            assetId = transaction.asset.id,
            assetSymbol = transaction.asset.symbol,
            assetName = transaction.asset.name,
            transactionType = transaction.transactionType,
            quantity = transaction.quantity,
            pricePerUnit = transaction.pricePerUnit,
            totalAmount = transaction.totalAmount,
            netAmount = transaction.netAmount,
            transactionDate = transaction.transactionDate,
            brokerageFee = transaction.brokerageFee,
            taxes = transaction.taxes,
            otherCharges = transaction.otherCharges,
            notes = transaction.notes,
            isSipTransaction = transaction.isSipTransaction,
            createdAt = transaction.createdAt
        )
    }
}
