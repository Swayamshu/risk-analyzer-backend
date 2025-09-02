package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.service.AnalyticsService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = ["http://localhost:3000"])
class AnalyticsController(
    private val analyticsService: AnalyticsService
) {

    @GetMapping("/portfolio/{portfolioId}/performance")
    fun getPortfolioPerformance(@PathVariable portfolioId: UUID): ResponseEntity<PortfolioPerformanceResponse> {
        val performance = analyticsService.getPortfolioPerformance(portfolioId)
        return ResponseEntity.ok(performance)
    }

    @GetMapping("/portfolio/{portfolioId}/analytics")
    fun getPortfolioAnalytics(@PathVariable portfolioId: UUID): ResponseEntity<PortfolioAnalyticsResponse> {
        val analytics = analyticsService.getPortfolioAnalytics(portfolioId)
        return ResponseEntity.ok(analytics)
    }

    @GetMapping("/user/{userId}")
    fun getUserAnalytics(@PathVariable userId: UUID): ResponseEntity<UserAnalyticsResponse> {
        val analytics = analyticsService.getUserAnalytics(userId)
        return ResponseEntity.ok(analytics)
    }
}
