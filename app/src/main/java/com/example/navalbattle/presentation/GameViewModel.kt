package com.example.navalbattle.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.navalbattle.domain.models.CellState
import com.example.navalbattle.domain.models.GameModel
import com.example.navalbattle.domain.models.GameStatus
import com.example.navalbattle.domain.repository.AuthRepository
import com.example.navalbattle.domain.repository.GameRepository
import com.example.navalbattle.domain.usecases.CheckHitUseCase
import com.example.navalbattle.domain.usecases.ShipPlacementUseCase
import com.example.navalbattle.domain.usecases.UpdateUserStatsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository,
    private val auth: AuthRepository,
    private val checkHitUseCase: CheckHitUseCase,
    private val shipPlacementUseCase: ShipPlacementUseCase,
    private val updateUserStatsUseCase: UpdateUserStatsUseCase
) : ViewModel() {

    private val _game = MutableStateFlow<GameModel?>(null)
    private val _navigateToGame = kotlinx.coroutines.flow.MutableSharedFlow<String>()

    private val _gameEndEvent = MutableSharedFlow<Boolean>(replay = 1)
    val gameEndEvent = _gameEndEvent.asSharedFlow()
    private var statsUpdated = false
    val navigateToGame = _navigateToGame.asSharedFlow()
    val game = _game.asStateFlow()

    private var gameJob: Job? = null

    fun createGame(playerId: String) {
        viewModelScope.launch {
            try {
                val gameId = repository.createGame(playerId)
                _navigateToGame.emit(gameId)
            } catch (e: Exception) {
                // Здесь можно добавить обработку ошибок (например, через SingleLiveEvent)
            }
        }
    }

    fun joinGame(gameId: String, playerId: String) {
        viewModelScope.launch {
            val success = repository.joinGame(gameId, playerId)

            if (success)
                _navigateToGame.emit(gameId)

        }
    }


    fun observeGame(gameId: String) {
        gameJob?.cancel()
        gameJob = viewModelScope.launch {
            repository.observeGame(gameId).collect { remoteGame ->
                if (remoteGame == null) return@collect
                if (statsUpdated && remoteGame.status == GameStatus.FINISHED) return@collect

                val localGame = _game.value
                val userId = auth.getCurrentUserUid()
                val isPlayer1 = remoteGame.player1Id == userId

                // Если мы в фазе расстановки, не даем сетевым данным затереть наш черновик
                val finalGame = if (remoteGame.status == GameStatus.PLACING || remoteGame.status == GameStatus.WAITING) {
                    if (isPlayer1) {
                        // Я — Игрок 1. Беру инфу из сети, но board1 оставляю свою локальную
                        remoteGame.copy(board1 = localGame?.board1 ?: remoteGame.board1)
                    } else {
                        // Я — Игрок 2. Беру инфу из сети, но board2 оставляю свою локальную
                        remoteGame.copy(board2 = localGame?.board2 ?: remoteGame.board2)
                    }
                } else {
                    // Если игра уже идет (ACTIVE), доверяем только базе данных
                    remoteGame
                }

                _game.value = finalGame

                if (remoteGame.status == GameStatus.FINISHED && !statsUpdated) {
                    statsUpdated = true
                    _gameEndEvent.emit(remoteGame.winnerId == userId)
                    handleGameEnd(remoteGame)
                }
            }
        }
    }

    fun stopObserving() {
        gameJob?.cancel()
    }

    private fun handleGameEnd(game: GameModel) {
        val currentUserId = auth.getCurrentUserUid() ?: return
        val isWinner = game.winnerId == currentUserId

        viewModelScope.launch {
            updateUserStatsUseCase(currentUserId, isWinner)
        }
    }

    fun makeMove(index: Int, isPlayer1: Boolean) {
        val currentGame = _game.value ?: return

        val myId = if (isPlayer1) currentGame.player1Id else currentGame.player2Id
        if (currentGame.turn != myId) return

        val updatedGame = checkHitUseCase(currentGame, index, isPlayer1)

        viewModelScope.launch {
            repository.updateGameState(currentGame.gameId, updatedGame)
        }
    }

    fun getCurrentUserId() :String?{
        return auth.getCurrentUserUid()
    }

    fun makeShot(x: Int, y: Int) {
        val currentGame = _game.value ?: return
        if(currentGame.status != GameStatus.ACTIVE) return
        val gameId = currentGame.gameId
        val currentUserId = auth.getCurrentUserUid()
        if (currentGame.turn != currentUserId) return

        val index = y * 10 + x
        val isPlayer1 = currentGame.player1Id == currentUserId

        val updatedGame = checkHitUseCase(currentGame, index, isPlayer1)

        if (updatedGame == currentGame) return

        viewModelScope.launch {
            repository.updateGameState(gameId, updatedGame)
        }
    }

    fun generateRandomPlacement() {
        val currentGame = _game.value ?: return
        val currentUserId = auth.getCurrentUserUid() ?: return

        val randomBoard = shipPlacementUseCase.generateRandomShips()

        _game.value = if (currentGame.player1Id == currentUserId) {
            currentGame.copy(board1 = randomBoard)
        } else {
            currentGame.copy(board2 = randomBoard)
        }
    }

    fun onReadyClicked() {
        val currentGame = _game.value ?: return
        val userId = auth.getCurrentUserUid() ?: return
        val isPlayer1 = currentGame.player1Id == userId

        val boardToSave = if (isPlayer1) currentGame.board1 else currentGame.board2
        if (!shipPlacementUseCase.validateExchange(boardToSave)) {
            return
        }
        viewModelScope.launch {
            repository.setPlayerReady(currentGame.gameId, isPlayer1, boardToSave)
        }
    }

    fun onCellClicked(x: Int, y: Int) {
        val currentGame = _game.value ?: return
        if (currentGame.status != GameStatus.PLACING && currentGame.status != GameStatus.WAITING) return

        val userId = auth.getCurrentUserUid() ?: return
        val isPlayer1 = currentGame.player1Id == userId
        val amIReady = if (isPlayer1) currentGame.isPlayer1Ready else currentGame.isPlayer2Ready

        if (amIReady) return

        val index = y * 10 + x
        val currentBoard = if (isPlayer1) currentGame.board1 else currentGame.board2
        val newBoard = currentBoard.toMutableList()

        val currentStatus = newBoard[index].status
        val newStatus = if (currentStatus == CellState.EMPTY) CellState.SHIP else CellState.EMPTY

        newBoard[index] = newBoard[index].copy(status = newStatus)

        _game.value = if (isPlayer1) {
            currentGame.copy(board1 = newBoard)
        } else {
            currentGame.copy(board2 = newBoard)
        }
    }

}