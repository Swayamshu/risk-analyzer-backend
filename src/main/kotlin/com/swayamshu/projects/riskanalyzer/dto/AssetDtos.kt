package com.swayamshu.projects.riskanalyzer.dto

data class AddAssetRequest(
    val portfolioId: Long,
    val ticker: String,
    val quantity: Double
)

data class AssetResponse(
    val id: Long,
    val ticker: String,
    val quantity: Double
)
