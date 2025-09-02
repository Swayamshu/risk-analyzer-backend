package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.service.AssetService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = ["http://localhost:3000"])
class AssetController(
    private val assetService: AssetService
) {

    @PostMapping
    fun createAsset(@Valid @RequestBody request: CreateAssetRequest): ResponseEntity<AssetResponse> {
        val asset = assetService.createAsset(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(asset)
    }

    @GetMapping("/{assetId}")
    fun getAssetById(@PathVariable assetId: UUID): ResponseEntity<AssetResponse> {
        val asset = assetService.getAssetById(assetId)
        return ResponseEntity.ok(asset)
    }

    @GetMapping("/symbol/{symbol}")
    fun getAssetBySymbol(@PathVariable symbol: String): ResponseEntity<AssetResponse> {
        val asset = assetService.getAssetBySymbol(symbol)
        return ResponseEntity.ok(asset)
    }

    @GetMapping("/search")
    fun searchAssets(@RequestParam searchTerm: String): ResponseEntity<List<AssetSearchResponse>> {
        val assets = assetService.searchAssets(searchTerm)
        return ResponseEntity.ok(assets)
    }

    @GetMapping("/{assetId}/price")
    fun getAssetPrice(@PathVariable assetId: UUID): ResponseEntity<AssetPriceResponse> {
        val price = assetService.getAssetPrice(assetId)
        return ResponseEntity.ok(price)
    }

    @GetMapping
    fun getAllAssets(): ResponseEntity<List<AssetResponse>> {
        val assets = assetService.getAllAssets()
        return ResponseEntity.ok(assets)
    }
}
