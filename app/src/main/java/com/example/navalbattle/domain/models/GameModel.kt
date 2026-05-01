package com.example.navalbattle.domain.models
import com.google.firebase.firestore.PropertyName

data class GameModel(
    val gameId: String = "",
    val player1Id: String = "",
    val player2Id: String = "",
    @get:PropertyName("isPlayer1Ready")
    @set:PropertyName("isPlayer1Ready")
    var isPlayer1Ready: Boolean = false,

    @get:PropertyName("isPlayer2Ready")
    @set:PropertyName("isPlayer2Ready")
    var isPlayer2Ready: Boolean = false,
    val turn: String = "",
    val status: GameStatus = GameStatus.WAITING,
    val board1: List<Cell> = List(100) { i -> Cell(x = i % 10, y = i / 10) },
    val board2: List<Cell> = List(100) { i -> Cell(x = i % 10, y = i / 10) },
    val winnerId: String? = null
)
