package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.Asset
import com.swayamshu.projects.riskanalyzer.entity.AssetType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional
import java.util.UUID

interface AssetRepository : JpaRepository<Asset, UUID> {

    fun findBySymbol(symbol: String): Optional<Asset>

    fun findByAssetTypeAndIsActive(assetType: AssetType, isActive: Boolean = true): List<Asset>

    @Query("SELECT a FROM Asset a WHERE a.symbol LIKE %:search% OR a.name LIKE %:search% AND a.isActive = true")
    fun searchBySymbolOrName(@Param("search") search: String): List<Asset>

    @Query("SELECT a FROM Asset a JOIN FETCH a.marketData WHERE a.id = :assetId AND a.isActive = true")
    fun findByIdWithMarketData(@Param("assetId") assetId: UUID): Optional<Asset>

    fun existsBySymbolAndIsActive(symbol: String, isActive: Boolean = true): Boolean

    fun findBySectorAndIsActive(sector: String, isActive: Boolean = true): List<Asset>
}
