package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.Asset
import org.springframework.data.jpa.repository.JpaRepository

interface AssetRepository : JpaRepository<Asset, Long>
