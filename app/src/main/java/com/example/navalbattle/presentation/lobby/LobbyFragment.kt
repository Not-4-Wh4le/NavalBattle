package com.example.navalbattle.presentation.lobby
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.navalbattle.R
import com.example.navalbattle.databinding.FragmentLobbyBinding
import com.example.navalbattle.presentation.AuthViewModel
import com.example.navalbattle.presentation.GameViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class LobbyFragment : Fragment(R.layout.fragment_lobby)  {
    private var _binding: FragmentLobbyBinding? = null
    private val binding get() = _binding!!

    private val gameViewModel: GameViewModel by viewModel()
    private val authViewModel: AuthViewModel by viewModel()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLobbyBinding.bind(view)

        val currentUserId = authViewModel.getCurrentUserUid() ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            authViewModel.userStats.collect { stats ->
                val avatarRes = if (stats.avatarId == 1) {
                    R.drawable.ic_avatar_1 //
                } else {
                    R.drawable.ic_avatar_2
                }
                binding.btnOpenProfile.setImageResource(avatarRes)
            }
        }
        binding.joinBtn.setOnClickListener {
            val gameId = binding.gameIdEt.text.toString()
            if (gameId.isNotEmpty()) {
                gameViewModel.joinGame(gameId, currentUserId)
            }
        }

        binding.btnOpenProfile.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            gameViewModel.navigateToGame.collect { gameId ->
                val bundle = Bundle().apply {
                    putString("gameId", gameId) // Ключ должен быть "gameId"
                }
                findNavController().navigate(R.id.action_lobby_to_game, bundle)
            }
        }

        binding.createGameBtn.setOnClickListener {
            val uid = authViewModel.getCurrentUserUid() ?: return@setOnClickListener
            gameViewModel.createGame(uid)
        }

        authViewModel.loadUserStats()

        //observeNavigation()
        observeStats()
    }

    private fun observeNavigation() {
        viewLifecycleOwner.lifecycleScope.launch {
            gameViewModel.game.collect { gameModel ->
                gameModel?.let {
                    val bundle = Bundle().apply {
                        putString("gameId", it.gameId)
                    }
                    findNavController().navigate(R.id.action_lobby_to_game, bundle)
                }
            }
        }
    }

    private fun observeStats() {
        viewLifecycleOwner.lifecycleScope.launch {
            authViewModel.userStats.collect { stats ->
                binding.winsTv.text = stats.wins.toString()
                binding.lossesTv.text = stats.losses.toString()

            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}