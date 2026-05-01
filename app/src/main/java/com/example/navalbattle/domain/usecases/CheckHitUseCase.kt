package com.example.navalbattle.domain.usecases

import com.example.navalbattle.domain.models.CellState
import com.example.navalbattle.domain.models.GameModel
import com.example.navalbattle.domain.models.GameStatus


class CheckHitUseCase {
    operator fun invoke(game: GameModel, index: Int, isPlayer1: Boolean): GameModel {
        val opponentBoard = if (isPlayer1) game.board2 else game.board1
        val targetCell = opponentBoard.getOrNull(index) ?: return game
        val currentState = targetCell.status

        if (currentState == CellState.HIT || currentState == CellState.MISS) return game

        val newBoard = opponentBoard.toMutableList()
        var nextTurn = game.turn
        var newStatus = game.status
        var winnerId = game.winnerId

        when (currentState) {
            CellState.SHIP -> {
                newBoard[index] = targetCell.copy(status = CellState.HIT)

                val hasShipsLeft = newBoard.any { it.status == CellState.SHIP }
                if (!hasShipsLeft) {
                    newStatus = GameStatus.FINISHED
                    winnerId = if (isPlayer1) game.player1Id else game.player2Id
                }
            }
            CellState.EMPTY -> {
                newBoard[index] = targetCell.copy(status = CellState.MISS)
                nextTurn = if (isPlayer1) game.player2Id else game.player1Id
            }
            else -> return game
        }

        return if (isPlayer1) {
            game.copy(
                board2 = newBoard,
                turn = nextTurn,
                status = newStatus,
                winnerId = winnerId
            )
        } else {
            game.copy(
                board1 = newBoard,
                turn = nextTurn,
                status = newStatus,
                winnerId = winnerId
            )
        }
    }
}