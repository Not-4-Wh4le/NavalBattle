package com.example.navalbattle.presentation.game

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.navalbattle.R
import com.example.navalbattle.databinding.FragmentGameBinding
import com.example.navalbattle.domain.models.Cell
import com.example.navalbattle.domain.models.CellState
import com.example.navalbattle.domain.models.GameModel
import com.example.navalbattle.domain.models.GameStatus
import com.example.navalbattle.presentation.GameViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class GameFragment : Fragment(R.layout.fragment_game) {
    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!
    private var isEndDialogShown = false
    private val viewModel: GameViewModel by viewModel()
    private lateinit var myAdapter: BoardAdapter
    private lateinit var enemyAdapter: BoardAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentGameBinding.bind(view)

        val gameId = arguments?.getString("gameId")
        if (gameId != null) {
            viewModel.observeGame(gameId)
        }

        setupRecyclerViews()

        binding.btnRandom.setOnClickListener {
            viewModel.generateRandomPlacement()
        }

        binding.btnReady.setOnClickListener {
            viewModel.onReadyClicked()
        }

        binding.btnCopyId.setOnClickListener {
            val currentGameId = viewModel.game.value?.gameId ?: return@setOnClickListener
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Game ID", currentGameId)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "ID скопирован", Toast.LENGTH_SHORT).show()
        }

        // Основной цикл обработки данных с защитой от утечек жизненного цикла
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Слушаем события завершения игры (SharedFlow)
                launch {
                    viewModel.gameEndEvent.collect { isWin ->
                        if (!isEndDialogShown) {
                            isEndDialogShown = true
                            showGameEndDialog(isWin)
                        }
                    }
                }

                // Слушаем изменения состояния игры (StateFlow)
                launch {
                    viewModel.game.collect { gameModel ->
                        gameModel?.let { renderUi(it) }
                    }
                }
            }
        }
    }

    private fun renderUi(model: GameModel) {
        val currentUserId = viewModel.getCurrentUserId()
        val isPlayer1 = model.player1Id == currentUserId

        val myBoard = if (isPlayer1) model.board1 else model.board2
        val enemyBoard = if (isPlayer1) model.board2 else model.board1

        myAdapter.submitList(myBoard)
        enemyAdapter.submitList(hideEnemyShips(enemyBoard, model.status))

        val isMyTurn = model.turn == currentUserId && model.status == GameStatus.ACTIVE

        binding.statusTv.text = when {
            model.status == GameStatus.FINISHED -> if (model.winnerId == currentUserId) "Победа! 🎉" else "Поражение... 💀"
            model.status != GameStatus.ACTIVE -> "Подготовка к бою..."
            isMyTurn -> "Ваш ход!"
            else -> "Ход противника..."
        }

        binding.enemyBoardRv.alpha = if (isMyTurn) 1.0f else 0.5f
        binding.enemyBoardRv.isEnabled = isMyTurn

        val amIReady = if (isPlayer1) model.isPlayer1Ready else model.isPlayer2Ready
        val isSetupPhase = model.status == GameStatus.WAITING || model.status == GameStatus.PLACING

        binding.btnCopyId.isVisible = isPlayer1 && model.status == GameStatus.WAITING
        binding.btnRandom.isVisible = isSetupPhase && !amIReady
        binding.btnReady.isVisible = isSetupPhase
        binding.btnReady.isEnabled = !amIReady
        binding.btnReady.text = if (amIReady) "Ожидание оппонента..." else "Готов"
    }

    private fun hideEnemyShips(board: List<Cell>, status: GameStatus): List<Cell> {
        if (status == GameStatus.FINISHED) return board
        return board.map { cell ->
            if (cell.status == CellState.SHIP) cell.copy(status = CellState.EMPTY) else cell
        }
    }

    private fun setupRecyclerViews() {
        myAdapter = BoardAdapter { x, y ->
            viewModel.onCellClicked(x, y)
        }
        enemyAdapter = BoardAdapter { x, y ->
            viewModel.makeShot(x, y)
        }

        binding.myBoardRv.adapter = myAdapter
        binding.enemyBoardRv.adapter = enemyAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        isEndDialogShown = false
        _binding = null
    }

    private fun showGameEndDialog(isWin: Boolean) {

        val title = if (isWin) "Победа! 🎉" else "Поражение... 💀"
        val message = if (isWin) "Вы разгромили флот противника!" else "Ваш флот пошел на дно."

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("В лобби") { dialog, _ ->
                viewModel.stopObserving()

                dialog.dismiss()

                val controller = findNavController()
                if (controller.currentDestination?.id == R.id.gameFragment) {
                    controller.popBackStack()
                }
            }
            .show()
    }
}