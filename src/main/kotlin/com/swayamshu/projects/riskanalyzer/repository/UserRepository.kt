package com.swayamshu.projects.riskanalyzer.repository

import com.swayamshu.projects.riskanalyzer.entity.User
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long>