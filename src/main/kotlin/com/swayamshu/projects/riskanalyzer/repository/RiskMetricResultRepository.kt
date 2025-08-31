package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.RiskMetricResult
import org.springframework.data.jpa.repository.JpaRepository

interface RiskMetricResultRepository : JpaRepository<RiskMetricResult, Long>
