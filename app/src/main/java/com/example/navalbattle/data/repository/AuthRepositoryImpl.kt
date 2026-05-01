package com.example.navalbattle.data.repository

import com.example.navalbattle.domain.models.UserStats
import com.example.navalbattle.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(private val auth: FirebaseAuth, private val firestore: FirebaseFirestore ) : AuthRepository {
    override suspend fun signIn(email: String, pass: String): Result<Unit> = try {
        auth.signInWithEmailAndPassword(email, pass).await()
        Result.success(Unit)

    } catch (e: Exception) { Result.failure(e) }

    override suspend fun getUserStats(uid: String): Result<UserStats> = try {
        val snapshot = firestore.collection("users").document(uid).get().await()
        val stats = snapshot.toObject(UserStats::class.java) ?: UserStats(uid = uid)
        Result.success(stats)
    } catch (e: Exception) { Result.failure(e) }

    override suspend fun signUp(email: String, pass: String, username: String): Result<Unit> {
        return try {
            // 1. Создаем пользователя в Auth
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val uid = result.user?.uid ?: throw Exception("UID null")

            val userStats = UserStats(
                uid = uid,
                username = username,
                avatarId = 1,
                wins = 0,
                losses = 0
            )

            firestore.collection("users").document(uid).set(userStats).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUserUid(): String? = auth.currentUser?.uid

    override suspend fun updateUserField(uid: String, field: String, value: Any) {
        firestore.collection("users").document(uid)
            .update(field, value)
            .await()
    }

    override fun signOut() {
        auth.signOut()
    }


}