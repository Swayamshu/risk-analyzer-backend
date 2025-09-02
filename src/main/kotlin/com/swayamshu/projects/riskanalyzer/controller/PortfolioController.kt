package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.service.PortfolioService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/portfolios")
@CrossOrigin(origins = ["http://localhost:3000"])
class PortfolioController(
    private val portfolioService: PortfolioService
) {

    @PostMapping
    fun createPortfolio(@Valid @RequestBody request: CreatePortfolioRequest): ResponseEntity<PortfolioResponse> {
        val portfolio = portfolioService.createPortfolio(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(portfolio)
    }

    @GetMapping("/{portfolioId}")
    fun getPortfolioById(@PathVariable portfolioId: UUID): ResponseEntity<PortfolioResponse> {
        val portfolio = portfolioService.getPortfolioById(portfolioId)
        return ResponseEntity.ok(portfolio)
    }

    @PutMapping("/{portfolioId}")
    fun updatePortfolio(
        @PathVariable portfolioId: UUID,
        @Valid @RequestBody request: UpdatePortfolioRequest
    ): ResponseEntity<PortfolioResponse> {
        val portfolio = portfolioService.updatePortfolio(portfolioId, request)
        return ResponseEntity.ok(portfolio)
    }

    @GetMapping
    fun getAllPortfolios(): ResponseEntity<List<PortfolioResponse>> {
        val portfolios = portfolioService.getAllPortfolios()
        return ResponseEntity.ok(portfolios)
    }

    @GetMapping("/user/{userId}")
    fun getPortfoliosByUserId(@PathVariable userId: UUID): ResponseEntity<List<PortfolioResponse>> {
        val portfolios = portfolioService.getPortfoliosByUserId(userId)
        return ResponseEntity.ok(portfolios)
    }

    @GetMapping("/{portfolioId}/composition")
    fun getPortfolioComposition(@PathVariable portfolioId: UUID): ResponseEntity<PortfolioCompositionResponse> {
        val composition = portfolioService.getPortfolioComposition(portfolioId)
        return ResponseEntity.ok(composition)
    }

    @DeleteMapping("/{portfolioId}")
    fun deletePortfolio(@PathVariable portfolioId: UUID): ResponseEntity<Void> {
        portfolioService.deletePortfolio(portfolioId)
        return ResponseEntity.noContent().build()
    }
}
