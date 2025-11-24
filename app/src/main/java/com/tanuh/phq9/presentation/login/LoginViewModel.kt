package com.tanuh.phq9.presentation.login

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanuh.phq9.domain.usecase.LoginUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUserUseCase: LoginUserUseCase
) : ViewModel() {

    private val _username = mutableStateOf("")
    val username: State<String> = _username

    private val _password = mutableStateOf("")
    val password: State<String> = _password

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _loginSuccess = mutableStateOf(false)
    val loginSuccess: State<Boolean> = _loginSuccess

    fun onUsernameChange(newValue: String) {
        _username.value = newValue
        _error.value = null
    }

    fun onPasswordChange(newValue: String) {
        _password.value = newValue
        _error.value = null
    }

    fun onError(message: String) {
        _error.value = message
        _isLoading.value = false
    }

    fun onLoginClick() {
        if (_username.value.isBlank() || _password.value.isBlank()) {
            _error.value = "Please enter both username and password"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val result = loginUserUseCase(_username.value.trim(), _password.value)
                _isLoading.value = false
                
                if (result.isSuccess) {
                    _loginSuccess.value = true
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Login failed. Please check your credentials."
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _error.value = "An error occurred: ${e.message}"
            }
        }
    }
}
