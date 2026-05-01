package com.example.navalbattle.domain.models

data class UserStats(
    val uid: String = "",
    val username: String = "Матрос",
    val avatarId: Int = 1,
    val wins: Int = 0,
    val losses: Int = 0,
    val gamesPlayed: Int = 0
)
