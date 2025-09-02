package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.service.RiskService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/risk")
@CrossOrigin(origins = ["http://localhost:3000"])
class RiskController(
    private val riskService: RiskService
) {

    @PostMapping("/{portfolioId}/analyze")
    fun analyzePortfolio(@PathVariable portfolioId: UUID): ResponseEntity<RiskAnalysisResponse> {
        val analysis = riskService.analyzePortfolio(portfolioId)
        return ResponseEntity.ok(analysis)
    }

    @GetMapping("/{portfolioId}/latest")
    fun getLatestRiskMetrics(@PathVariable portfolioId: UUID): ResponseEntity<RiskAnalysisResponse> {
        val analysis = riskService.getLatestRiskMetrics(portfolioId)
        return if (analysis != null) {
            ResponseEntity.ok(analysis)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/{portfolioId}/history")
    fun getRiskHistory(@PathVariable portfolioId: UUID): ResponseEntity<RiskHistoryResponse> {
        val history = riskService.getRiskHistory(portfolioId)
        return ResponseEntity.ok(history)
    }
}