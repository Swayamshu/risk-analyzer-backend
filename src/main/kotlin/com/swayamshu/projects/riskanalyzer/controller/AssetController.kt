package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.AddAssetRequest
import com.swayamshu.projects.riskanalyzer.dto.AssetResponse
import com.swayamshu.projects.riskanalyzer.service.AssetService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/assets")
class AssetController(
    private val assetService: AssetService
) {
    @PostMapping
    fun addAsset(@RequestBody request: AddAssetRequest): AssetResponse =
        assetService.addAsset(request)
}
