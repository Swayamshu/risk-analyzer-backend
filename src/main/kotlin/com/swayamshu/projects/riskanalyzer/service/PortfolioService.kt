package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.CreatePortfolioRequest
import com.swayamshu.projects.riskanalyzer.dto.PortfolioResponse
import com.swayamshu.projects.riskanalyzer.entity.Portfolio
import com.swayamshu.projects.riskanalyzer.repository.PortfolioRepository
import com.swayamshu.projects.riskanalyzer.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class PortfolioService(
    private val portfolioRepository: PortfolioRepository,
    private val userRepository: UserRepository
) {
    fun createPortfolio(request: CreatePortfolioRequest): PortfolioResponse {
        val user = userRepository.findById(request.userId)
            .orElseThrow { IllegalArgumentException("User not found") }

        val portfolio = portfolioRepository.save(Portfolio(name = request.name, user = user))

        return PortfolioResponse(portfolio.id, portfolio.name, portfolio.user.id)
    }

    fun getPortfolios(): List<PortfolioResponse> =
        portfolioRepository.findAll().map {
            PortfolioResponse(it.id, it.name, it.user.id)
        }
}
