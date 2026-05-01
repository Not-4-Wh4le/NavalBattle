package com.example.navalbattle.domain.repository

import com.example.navalbattle.domain.models.Cell
import com.example.navalbattle.domain.models.GameModel
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createGame(playerId: String): String

    suspend fun joinGame(gameId: String, playerId: String): Boolean

    fun observeGame(gameId: String): Flow<GameModel?>

    suspend fun updateMove(gameId: String, moveIndex: Int)

    suspend fun updateGameState(gameId: String, updatedGame: GameModel)

    suspend fun setPlayerReady(gameId: String, isPlayer1: Boolean, board: List<Cell>): Boolean

}