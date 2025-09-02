package com.swayamshu.projects.riskanalyzer.service

import com.swayamshu.projects.riskanalyzer.dto.*
import com.swayamshu.projects.riskanalyzer.entity.User
import com.swayamshu.projects.riskanalyzer.repository.UserRepository
import com.swayamshu.projects.riskanalyzer.repository.PortfolioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val portfolioRepository: PortfolioRepository
) {

    fun createUser(request: CreateUserRequest): UserResponse {
        // Check if email already exists
        if (userRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("User with email ${request.email} already exists")
        }

        val user = User(
            name = request.name,
            email = request.email,
            phoneNumber = request.phoneNumber,
            dateOfBirth = request.dateOfBirth,
            riskTolerance = request.riskTolerance
        )

        val savedUser = userRepository.save(user)
        return mapToUserResponse(savedUser)
    }

    fun getUserById(userId: UUID): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }

        return mapToUserResponse(user)
    }

    fun updateUser(userId: UUID, request: UpdateUserRequest): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }

        val updatedUser = user.copy(
            name = request.name ?: user.name,
            phoneNumber = request.phoneNumber ?: user.phoneNumber,
            dateOfBirth = request.dateOfBirth ?: user.dateOfBirth,
            riskTolerance = request.riskTolerance ?: user.riskTolerance
        )

        val savedUser = userRepository.save(updatedUser)
        return mapToUserResponse(savedUser)
    }

    fun getAllUsers(): List<UserResponse> {
        return userRepository.findAllActiveUsers()
            .map { mapToUserResponse(it) }
    }

    fun getUserSummary(userId: UUID): UserSummaryResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }

        val portfolios = portfolioRepository.findByUserIdAndIsActive(userId)

        // TODO: Calculate actual financial metrics
        return UserSummaryResponse(
            id = user.id,
            name = user.name,
            email = user.email,
            totalPortfolios = portfolios.size,
            totalInvestment = "₹0", // Placeholder
            totalCurrentValue = "₹0", // Placeholder
            totalGainLoss = "₹0", // Placeholder
            totalGainLossPercentage = "0%" // Placeholder
        )
    }

    fun deleteUser(userId: UUID) {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found with id: $userId") }

        val deactivatedUser = user.copy(isActive = false)
        userRepository.save(deactivatedUser)
    }

    private fun mapToUserResponse(user: User): UserResponse {
        return UserResponse(
            id = user.id,
            name = user.name,
            email = user.email,
            phoneNumber = user.phoneNumber,
            dateOfBirth = user.dateOfBirth,
            riskTolerance = user.riskTolerance,
            createdAt = user.createdAt,
            portfolioCount = user.portfolios.size
        )
    }
}
