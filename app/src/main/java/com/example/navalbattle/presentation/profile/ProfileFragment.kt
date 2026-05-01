package com.example.navalbattle.presentation.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.navalbattle.R
import com.example.navalbattle.databinding.FragmentProfileBinding
import com.example.navalbattle.presentation.AuthViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class ProfileFragment : Fragment(R.layout.fragment_profile) {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModel()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        viewModel.loadUserStats()

        binding.logoutBtn.setOnClickListener {
            viewModel.logout()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.authState.collect { isLoggedIn ->
                if (isLoggedIn == false) {
                    findNavController().navigate(R.id.action_profile_to_login)
                }
            }
        }

        observeViewModel()

        binding.btnSaveNickname.setOnClickListener {
            val newName = binding.usernameEt.text.toString()
            if (newName.isNotEmpty()) {
                viewModel.updateUsername(newName)
            }
        }

        binding.btnAvatar1.setOnClickListener { viewModel.updateAvatar(1) }
        binding.btnAvatar2.setOnClickListener { viewModel.updateAvatar(2) }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.userStats.collect { stats ->
                binding.usernameEt.setText(stats.username)

                val resId = if (stats.avatarId == 1) R.drawable.ic_avatar_1 else R.drawable.ic_avatar_2
                binding.currentAvatarIv.setImageResource(resId)

                binding.btnAvatar1.alpha = if (stats.avatarId == 1) 1f else 0.5f
                binding.btnAvatar2.alpha = if (stats.avatarId == 2) 1f else 0.5f
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}