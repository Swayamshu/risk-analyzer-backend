package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.AddAssetRequest
import com.swayamshu.projects.riskanalyzer.dto.AssetResponse
import com.swayamshu.projects.riskanalyzer.entity.Asset
import com.swayamshu.projects.riskanalyzer.repository.AssetRepository
import com.swayamshu.projects.riskanalyzer.repository.PortfolioRepository
import org.springframework.stereotype.Service

@Service
class AssetService(
    private val assetRepository: AssetRepository,
    private val portfolioRepository: PortfolioRepository
) {
    fun addAsset(request: AddAssetRequest): AssetResponse {
        val portfolio = portfolioRepository.findById(request.portfolioId)
            .orElseThrow { IllegalArgumentException("Portfolio not found") }

        val asset = assetRepository.save(
            Asset(ticker = request.ticker, quantity = request.quantity, portfolio = portfolio)
        )

        return AssetResponse(asset.id, asset.ticker, asset.quantity)
    }
}
