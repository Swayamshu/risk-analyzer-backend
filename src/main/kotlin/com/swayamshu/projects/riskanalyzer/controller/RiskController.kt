package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.RiskAnalysisResponse
import com.swayamshu.projects.riskanalyzer.service.RiskService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/risk")
class RiskController(
    private val riskService: RiskService
) {
    @GetMapping("/{portfolioId}")
    fun analyzePortfolio(@PathVariable portfolioId: Long): RiskAnalysisResponse =
        riskService.analyzePortfolio(portfolioId)
}