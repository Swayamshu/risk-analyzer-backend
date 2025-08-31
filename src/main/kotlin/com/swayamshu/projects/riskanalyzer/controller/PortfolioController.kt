package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.CreatePortfolioRequest
import com.swayamshu.projects.riskanalyzer.dto.PortfolioResponse
import com.swayamshu.projects.riskanalyzer.service.PortfolioService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/portfolios")
class PortfolioController(
    private val portfolioService: PortfolioService
) {
    @PostMapping
    fun createPortfolio(@RequestBody request: CreatePortfolioRequest): PortfolioResponse =
        portfolioService.createPortfolio(request)

    @GetMapping
    fun getPortfolios(): List<PortfolioResponse> = portfolioService.getPortfolios()
}
