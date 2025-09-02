package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional
import java.util.UUID

interface UserRepository : JpaRepository<User, UUID> {

    fun findByEmail(email: String): Optional<User>

    fun existsByEmail(email: String): Boolean

    @Query("SELECT u FROM User u WHERE u.isActive = true")
    fun findAllActiveUsers(): List<User>

    @Query("SELECT u FROM User u JOIN FETCH u.portfolios WHERE u.id = :userId AND u.isActive = true")
    fun findByIdWithPortfolios(@Param("userId") userId: UUID): Optional<User>
}
