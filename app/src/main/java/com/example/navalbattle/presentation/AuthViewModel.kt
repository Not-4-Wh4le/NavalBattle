package com.example.navalbattle.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.navalbattle.domain.models.UserStats
import com.example.navalbattle.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _authState = MutableStateFlow<Boolean?>(null)
    val authState = _authState.asStateFlow()

    private val _userStats = MutableStateFlow(UserStats())
    val userStats = _userStats.asStateFlow()
    fun login(email: String, pass: String) {
        viewModelScope.launch {
            val result = repository.signIn(email, pass)
            _authState.value = result.isSuccess
        }
    }

    fun register(email: String, pass: String, username: String) {
        viewModelScope.launch {
            val result = repository.signUp(email, pass, username)
            _authState.value = result.isSuccess
        }
    }

    fun getCurrentUserUid() : String? {
        return repository.getCurrentUserUid()
    }

    fun loadUserStats() {
        val uid = repository.getCurrentUserUid() ?: return
        viewModelScope.launch {
            repository.getUserStats(uid).onSuccess { stats ->
                _userStats.value = stats
            }.onFailure {
                _userStats.value = UserStats(uid = uid)
            }
        }
    }

    fun updateUsername(newName: String) {
        val uid = repository.getCurrentUserUid() ?: return
        viewModelScope.launch {
            repository.updateUserField(uid, "username", newName)
            loadUserStats() // Обновляем локальное состояние после записи
        }
    }

    fun updateAvatar(avatarId: Int) {
        val uid = repository.getCurrentUserUid() ?: return
        viewModelScope.launch {
            repository.updateUserField(uid, "avatarId", avatarId)
            loadUserStats()
        }
    }

    fun checkCurrentUser() {
        val user = repository.getCurrentUserUid()
        if (user != null) {
            _authState.value = true
        }
    }

    fun logout() {
        repository.signOut()
        _authState.value = false
        _userStats.value = UserStats()
    }
}