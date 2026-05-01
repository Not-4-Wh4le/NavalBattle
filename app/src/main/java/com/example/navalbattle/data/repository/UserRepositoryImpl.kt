package com.example.navalbattle.data.repository

import com.example.navalbattle.domain.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class UserRepositoryImpl(private val firestore: FirebaseFirestore) : UserRepository {

    override suspend fun updateUserStats(userId: String, isWinner: Boolean) {
        val userRef = firestore.collection("users").document(userId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val currentWins = snapshot.getLong("wins") ?: 0
            val currentLosses = snapshot.getLong("losses") ?: 0
            val currentTotal = snapshot.getLong("gamesPlayed") ?: 0

            val updates = mutableMapOf<String, Any>(
                "gamesPlayed" to currentTotal + 1
            )
            if (isWinner) {
                updates["wins"] = currentWins + 1
            } else {
                updates["losses"] = currentLosses + 1
            }
            transaction.set(userRef, updates, SetOptions.merge())
            null
        }.await()
    }
}