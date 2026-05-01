package com.example.navalbattle.domain.repository

interface UserRepository {
    suspend fun updateUserStats(userId: String, isWinner: Boolean)
}