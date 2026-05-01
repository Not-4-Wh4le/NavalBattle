package com.example.navalbattle.presentation.auth

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.navalbattle.R
import com.example.navalbattle.databinding.FragmentLoginBinding
import com.example.navalbattle.presentation.AuthViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class LoginFragment : Fragment(R.layout.fragment_login) {

    // Паттерн для избежания утечек памяти во фрагментах
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModel()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.authState.collect { isLoggedIn ->
                if (isLoggedIn == true && findNavController().currentDestination?.id == R.id.loginFragment) {
                    findNavController().navigate(R.id.action_login_to_lobby)
                }
            }
        }

        binding.loginBtn.setOnClickListener {
            val email = binding.emailEt.text.toString()
            val pass = binding.passwordEt.text.toString()
            viewModel.login(email, pass)
        }

        binding.toRegisterBtn.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }
        viewModel.checkCurrentUser()
         //observeState()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.authState.collect { success ->
                if (success == true) {
                    findNavController().navigate(R.id.action_login_to_lobby)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}