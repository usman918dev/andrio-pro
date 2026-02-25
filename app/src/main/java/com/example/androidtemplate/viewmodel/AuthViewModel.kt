package com.example.androidtemplate.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidtemplate.repository.AuthRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _authState = MutableLiveData<AuthUiState>(AuthUiState.Idle)
    val authState: LiveData<AuthUiState> get() = _authState

    private val _registerState = MutableLiveData<AuthUiState>(AuthUiState.Idle)
    val registerState: LiveData<AuthUiState> get() = _registerState

    fun isUserLoggedIn(): Boolean = authRepository.isUserLoggedIn()

    fun loginWithEmail(email: String, password: String) {
        _authState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.loginWithEmail(email, password).collect { result ->
                result.onSuccess {
                    _authState.value = AuthUiState.Success
                }.onFailure { exception ->
                    _authState.value = AuthUiState.Error(
                        exception.message ?: "Login failed. Please try again."
                    )
                }
            }
        }
    }

    fun registerWithEmail(username: String, email: String, password: String) {
        _registerState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.registerWithEmail(username, email, password).collect { result ->
                result.onSuccess {
                    _registerState.value = AuthUiState.Success
                }.onFailure { exception ->
                    _registerState.value = AuthUiState.Error(
                        exception.message ?: "Registration failed. Please try again."
                    )
                }
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun resetState() {
        _authState.value = AuthUiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = AuthUiState.Idle
    }
}
