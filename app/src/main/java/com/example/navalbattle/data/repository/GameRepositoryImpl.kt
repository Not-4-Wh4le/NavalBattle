package com.example.navalbattle.data.repository

import android.util.Log
import com.example.navalbattle.domain.models.Cell
import com.example.navalbattle.domain.models.GameModel
import com.example.navalbattle.domain.models.GameStatus
import com.example.navalbattle.domain.repository.GameRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameRepositoryImpl(
    private val db: FirebaseFirestore
) : GameRepository {

    private val gamesCollection = db.collection("games")

    override suspend fun createGame(playerId: String): String {
        val newGame = GameModel(
            player1Id = playerId,
            status = GameStatus.WAITING,
            turn = playerId
        )
        val documentRef = gamesCollection.add(newGame).await()
        val gameId = documentRef.id

        gamesCollection.document(gameId).update("gameId", gameId).await()

        return gameId
    }

    override suspend fun joinGame(gameId: String, playerId: String): Boolean {
        return try {
            val gameRef = db.collection("games").document(gameId)
            val snapshot = gameRef.get().await()
            val game = snapshot.toObject(GameModel::class.java)

            if (game == null || game.status == GameStatus.FINISHED || game.status == GameStatus.ACTIVE) {
                return false
            }

            gameRef.update("player2Id", playerId, "status", GameStatus.PLACING).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun observeGame(gameId: String): Flow<GameModel?> {
        return gamesCollection.document(gameId).snapshots().map { snapshot ->
            snapshot.toObject(GameModel::class.java)
        }
    }

    override suspend fun updateMove(gameId: String, moveIndex: Int) {
        gamesCollection.document(gameId).update("pendingMove", moveIndex).await()
    }

    override suspend fun updateGameState(gameId: String, updatedGame: GameModel) {
        val updates = mapOf(
            "board1" to updatedGame.board1,
            "board2" to updatedGame.board2,
            "turn" to updatedGame.turn,
            "status" to updatedGame.status.name,
            "winnerId" to (updatedGame.winnerId ?: "")
        )
        gamesCollection.document(gameId).update(updates).await()
    }

    override suspend fun setPlayerReady(gameId: String, isPlayer1: Boolean, board: List<Cell>): Boolean {
        val gameRef = db.collection("games").document(gameId)

        return try {
            db.runTransaction { transaction ->
                val snapshot = transaction.get(gameRef)
                val game = snapshot.toObject(GameModel::class.java) ?: return@runTransaction false

                val updates = mutableMapOf<String, Any>()

                if (isPlayer1) {
                    updates["isPlayer1Ready"] = true
                    updates["board1"] = board
                } else {
                    updates["isPlayer2Ready"] = true
                    updates["board2"] = board
                }

                val p1Ready = if (isPlayer1) true else (snapshot.getBoolean("isPlayer1Ready") ?: false)
                val p2Ready = if (!isPlayer1) true else (snapshot.getBoolean("isPlayer2Ready") ?: false)

                if (p1Ready && p2Ready) {
                    updates["status"] = GameStatus.ACTIVE.name
                }

                transaction.update(gameRef, updates)
                true
            }.await()
        } catch (e: Exception) {
            Log.e("FIRESTORE", "Transaction failed: ${e.message}")
            false
        }
    }
}