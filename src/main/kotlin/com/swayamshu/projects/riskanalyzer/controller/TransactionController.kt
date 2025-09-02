package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.entity.TransactionType
import com.swayamshu.projects.riskanalyzer.service.TransactionService
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime
import java.util.UUID

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = ["http://localhost:3000"])
class TransactionController(
    private val transactionService: TransactionService
) {

    @PostMapping
    fun createTransaction(@Valid @RequestBody request: CreateTransactionRequest): ResponseEntity<TransactionResponse> {
        val transaction = transactionService.createTransaction(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction)
    }

    @GetMapping("/{transactionId}")
    fun getTransactionById(@PathVariable transactionId: UUID): ResponseEntity<TransactionResponse> {
        val transaction = transactionService.getTransactionById(transactionId)
        return ResponseEntity.ok(transaction)
    }

    @PutMapping("/{transactionId}")
    fun updateTransaction(
        @PathVariable transactionId: UUID,
        @Valid @RequestBody request: CreateTransactionRequest
    ): ResponseEntity<TransactionResponse> {
        val transaction = transactionService.updateTransaction(transactionId, request)
        return ResponseEntity.ok(transaction)
    }

    @DeleteMapping("/{transactionId}")
    fun deleteTransaction(@PathVariable transactionId: UUID): ResponseEntity<Void> {
        transactionService.deleteTransaction(transactionId)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/portfolio/{portfolioId}")
    fun getTransactionsByPortfolio(@PathVariable portfolioId: UUID): ResponseEntity<List<TransactionResponse>> {
        val transactions = transactionService.getTransactionsByPortfolio(portfolioId)
        return ResponseEntity.ok(transactions)
    }

    @GetMapping("/portfolio/{portfolioId}/type/{transactionType}")
    fun getTransactionsByType(
        @PathVariable portfolioId: UUID,
        @PathVariable transactionType: TransactionType
    ): ResponseEntity<List<TransactionResponse>> {
        val transactions = transactionService.getTransactionsByType(portfolioId, transactionType)
        return ResponseEntity.ok(transactions)
    }

    @GetMapping("/portfolio/{portfolioId}/date-range")
    fun getTransactionsByDateRange(
        @PathVariable portfolioId: UUID,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startDate: LocalDateTime,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endDate: LocalDateTime
    ): ResponseEntity<List<TransactionResponse>> {
        val transactions = transactionService.getTransactionsByDateRange(portfolioId, startDate, endDate)
        return ResponseEntity.ok(transactions)
    }

    @GetMapping("/portfolio/{portfolioId}/summary")
    fun getTransactionSummary(@PathVariable portfolioId: UUID): ResponseEntity<TransactionSummaryResponse> {
        val summary = transactionService.getTransactionSummary(portfolioId)
        return ResponseEntity.ok(summary)
    }

    @GetMapping("/portfolio/{portfolioId}/asset/{assetId}")
    fun getAssetTransactions(
        @PathVariable portfolioId: UUID,
        @PathVariable assetId: UUID
    ): ResponseEntity<List<TransactionResponse>> {
        val transactions = transactionService.getAssetTransactions(portfolioId, assetId)
        return ResponseEntity.ok(transactions)
    }
}
