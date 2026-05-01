package com.example.navalbattle.domain.usecases

import com.example.navalbattle.domain.repository.UserRepository


class UpdateUserStatsUseCase(private val repository: UserRepository) {

    suspend operator fun invoke(userId: String, isWinner: Boolean) {
        repository.updateUserStats(userId, isWinner)
    }
}