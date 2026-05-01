package com.example.navalbattle.domain.repository

import com.example.navalbattle.domain.models.UserStats

interface AuthRepository {
    suspend fun signIn(email: String, pass: String): Result<Unit>
    suspend fun signUp(email: String, pass: String,  username: String): Result<Unit>
    fun getCurrentUserUid(): String?

    suspend fun getUserStats(uid: String): Result<UserStats>

    suspend fun updateUserField(uid: String, field: String, value: Any)
    fun signOut()
}