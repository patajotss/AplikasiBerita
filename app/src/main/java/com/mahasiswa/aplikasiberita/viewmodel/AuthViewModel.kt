package com.mahasiswa.aplikasiberita.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mahasiswa.aplikasiberita.data.database.AppDatabase
import com.mahasiswa.aplikasiberita.data.entity.User
import com.mahasiswa.aplikasiberita.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: UserRepository

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState

    init {
        val userDao = AppDatabase.getDatabase(application).userDao()
        repository = UserRepository(userDao)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                val user = repository.login(email, password)
                if (user != null) {
                    _currentUser.value = user
                    _authState.value = AuthState.Success
                } else {
                    _authState.value = AuthState.Error("Email atau password salah")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading

                // Check if email already exists
                val existingUser = repository.getUserByEmail(email)
                if (existingUser != null) {
                    _authState.value = AuthState.Error("Email sudah terdaftar")
                    return@launch
                }

                val newUser = User(
                    name = name,
                    email = email,
                    password = password,
                    role = "user"
                )
                repository.insertUser(newUser)
                _authState.value = AuthState.RegisterSuccess
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _authState.value = AuthState.Initial
    }

    fun resetAuthState() {
        _authState.value = AuthState.Initial
    }

    fun isAdmin(): Boolean {
        return _currentUser.value?.role == "admin"
    }

    fun getCurrentUserId(): Int {
        return _currentUser.value?.id ?: 0
    }
}

sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    object RegisterSuccess : AuthState()
    data class Error(val message: String) : AuthState()
}