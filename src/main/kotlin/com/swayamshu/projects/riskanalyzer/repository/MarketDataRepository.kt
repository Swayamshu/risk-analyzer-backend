package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.MarketData
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime
import java.util.Optional
import java.util.UUID

interface MarketDataRepository : JpaRepository<MarketData, UUID> {

    @Query("SELECT m FROM MarketData m WHERE m.asset.id = :assetId ORDER BY m.priceDate DESC LIMIT 1")
    fun findLatestByAssetId(@Param("assetId") assetId: UUID): Optional<MarketData>

    fun findByAssetIdAndPriceDateBetweenOrderByPriceDateDesc(
        assetId: UUID,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): List<MarketData>

    fun findByAssetIdOrderByPriceDateDesc(assetId: UUID): List<MarketData>

    @Query("SELECT m FROM MarketData m WHERE m.asset.symbol = :symbol ORDER BY m.priceDate DESC LIMIT 1")
    fun findLatestByAssetSymbol(@Param("symbol") symbol: String): Optional<MarketData>

    fun existsByAssetIdAndPriceDate(assetId: UUID, priceDate: LocalDateTime): Boolean

    @Query("SELECT m FROM MarketData m WHERE m.priceDate >= :fromDate")
    fun findAllFromDate(@Param("fromDate") fromDate: LocalDateTime): List<MarketData>
}
