package com.swayamshu.projects.riskanalyzer.controller

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.service.SIPService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.util.UUID

@RestController
@RequestMapping("/api/sips")
@CrossOrigin(origins = ["http://localhost:3000"])
class SIPController(
    private val sipService: SIPService
) {

    @PostMapping
    fun createSIP(@Valid @RequestBody request: CreateSIPRequest): ResponseEntity<SIPResponse> {
        val sip = sipService.createSIP(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(sip)
    }

    @GetMapping("/{sipId}")
    fun getSIPById(@PathVariable sipId: UUID): ResponseEntity<SIPResponse> {
        val sip = sipService.getSIPById(sipId)
        return ResponseEntity.ok(sip)
    }

    @PutMapping("/{sipId}")
    fun updateSIP(
        @PathVariable sipId: UUID,
        @Valid @RequestBody request: UpdateSIPRequest
    ): ResponseEntity<SIPResponse> {
        val sip = sipService.updateSIP(sipId, request)
        return ResponseEntity.ok(sip)
    }

    @GetMapping("/portfolio/{portfolioId}")
    fun getSIPsByPortfolio(@PathVariable portfolioId: UUID): ResponseEntity<List<SIPResponse>> {
        val sips = sipService.getSIPsByPortfolio(portfolioId)
        return ResponseEntity.ok(sips)
    }

    @GetMapping("/portfolio/{portfolioId}/active")
    fun getActiveSIPs(@PathVariable portfolioId: UUID): ResponseEntity<List<SIPResponse>> {
        val sips = sipService.getActiveSIPs(portfolioId)
        return ResponseEntity.ok(sips)
    }

    @GetMapping("/portfolio/{portfolioId}/summary")
    fun getSIPSummary(@PathVariable portfolioId: UUID): ResponseEntity<SIPSummaryResponse> {
        val summary = sipService.getSIPSummary(portfolioId)
        return ResponseEntity.ok(summary)
    }

    @PutMapping("/{sipId}/pause")
    fun pauseSIP(@PathVariable sipId: UUID): ResponseEntity<SIPResponse> {
        val sip = sipService.pauseSIP(sipId)
        return ResponseEntity.ok(sip)
    }

    @PutMapping("/{sipId}/resume")
    fun resumeSIP(@PathVariable sipId: UUID): ResponseEntity<SIPResponse> {
        val sip = sipService.resumeSIP(sipId)
        return ResponseEntity.ok(sip)
    }

    @PutMapping("/{sipId}/cancel")
    fun cancelSIP(@PathVariable sipId: UUID): ResponseEntity<SIPResponse> {
        val sip = sipService.cancelSIP(sipId)
        return ResponseEntity.ok(sip)
    }

    @PostMapping("/{sipId}/execute")
    fun executeSIP(
        @PathVariable sipId: UUID,
        @RequestParam currentPrice: BigDecimal
    ): ResponseEntity<TransactionResponse> {
        val transaction = sipService.executeSIP(sipId, currentPrice)
        return ResponseEntity.ok(transaction)
    }

    @GetMapping("/due-for-execution")
    fun getSIPsDueForExecution(): ResponseEntity<List<SIPResponse>> {
        val sips = sipService.getSIPsDueForExecution()
        return ResponseEntity.ok(sips)
    }
}
