package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.entity.Asset
import com.swayamshu.projects.riskanalyzer.repository.AssetRepository
import com.swayamshu.projects.riskanalyzer.repository.MarketDataRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class AssetService(
    private val assetRepository: AssetRepository,
    private val marketDataRepository: MarketDataRepository
) {

    fun createAsset(request: CreateAssetRequest): AssetResponse {
        // Check if asset with symbol already exists
        if (assetRepository.existsBySymbolAndIsActive(request.symbol)) {
            throw IllegalArgumentException("Asset with symbol '${request.symbol}' already exists")
        }

        val asset = Asset(
            symbol = request.symbol.uppercase(),
            name = request.name,
            assetType = request.assetType,
            sector = request.sector,
            industry = request.industry,
            exchange = request.exchange,
            currency = request.currency,
            isin = request.isin
        )

        val savedAsset = assetRepository.save(asset)
        return mapToAssetResponse(savedAsset)
    }

    fun getAssetById(assetId: UUID): AssetResponse {
        val asset = assetRepository.findById(assetId)
            .orElseThrow { IllegalArgumentException("Asset not found with id: $assetId") }

        return mapToAssetResponse(asset)
    }

    fun getAssetBySymbol(symbol: String): AssetResponse {
        val asset = assetRepository.findBySymbol(symbol.uppercase())
            .orElseThrow { IllegalArgumentException("Asset not found with symbol: $symbol") }

        return mapToAssetResponse(asset)
    }

    fun searchAssets(searchTerm: String): List<AssetSearchResponse> {
        return assetRepository.searchBySymbolOrName(searchTerm)
            .map { asset ->
                val latestPrice = marketDataRepository.findLatestByAssetId(asset.id)
                AssetSearchResponse(
                    id = asset.id,
                    symbol = asset.symbol,
                    name = asset.name,
                    assetType = asset.assetType,
                    exchange = asset.exchange,
                    currentPrice = latestPrice.orElse(null)?.closePrice
                )
            }
    }

    fun getAssetPrice(assetId: UUID): AssetPriceResponse {
        val asset = assetRepository.findById(assetId)
            .orElseThrow { IllegalArgumentException("Asset not found with id: $assetId") }

        val latestPrice = marketDataRepository.findLatestByAssetId(assetId)
            .orElseThrow { IllegalArgumentException("No price data available for asset: ${asset.symbol}") }

        // TODO: Calculate previous close and change percentage
        return AssetPriceResponse(
            assetId = asset.id,
            symbol = asset.symbol,
            currentPrice = latestPrice.closePrice,
            previousClose = null, // TODO: Get previous day's close
            changeAmount = null, // TODO: Calculate change
            changePercentage = null, // TODO: Calculate percentage change
            lastUpdated = latestPrice.priceDate
        )
    }

    fun getAllAssets(): List<AssetResponse> {
        return assetRepository.findAll()
            .filter { it.isActive }
            .map { mapToAssetResponse(it) }
    }

    private fun mapToAssetResponse(asset: Asset): AssetResponse {
        val latestPrice = marketDataRepository.findLatestByAssetId(asset.id)

        return AssetResponse(
            id = asset.id,
            symbol = asset.symbol,
            name = asset.name,
            assetType = asset.assetType,
            sector = asset.sector,
            industry = asset.industry,
            exchange = asset.exchange,
            currency = asset.currency,
            isin = asset.isin,
            currentPrice = latestPrice.orElse(null)?.closePrice,
            lastUpdated = latestPrice.orElse(null)?.priceDate,
            isActive = asset.isActive
        )
    }
}
