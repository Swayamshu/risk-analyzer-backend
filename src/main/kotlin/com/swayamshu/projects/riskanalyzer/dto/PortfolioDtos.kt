package com.swayamshu.projects.riskanalyzer.dto

data class CreatePortfolioRequest(
    val userId: Long,
    val name: String
)

data class PortfolioResponse(
    val id: Long,
    val name: String,
    val userId: Long
)
