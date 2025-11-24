package com.tanuh.phq9.presentation.signup

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanuh.phq9.domain.usecase.SignupUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignupViewModel @Inject constructor(
    private val signupUserUseCase: SignupUserUseCase
) : ViewModel() {

    private val _username = mutableStateOf("")
    val username: State<String> = _username

    private val _password = mutableStateOf("")
    val password: State<String> = _password

    private val _confirmPassword = mutableStateOf("")
    val confirmPassword: State<String> = _confirmPassword

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _signupSuccess = mutableStateOf(false)
    val signupSuccess: State<Boolean> = _signupSuccess

    fun onUsernameChange(newValue: String) {
        _username.value = newValue
        _error.value = null
    }

    fun onPasswordChange(newValue: String) {
        _password.value = newValue
        _error.value = null
    }

    fun onConfirmPasswordChange(newValue: String) {
        _confirmPassword.value = newValue
        _error.value = null
    }

    fun onError(message: String) {
        _error.value = message
        _isLoading.value = false
    }

    fun onSignupClick() {
        if (_username.value.isBlank()) {
            _error.value = "Please enter a username"
            return
        }

        if (_password.value.isBlank()) {
            _error.value = "Please enter a password"
            return
        }

        if (_password.value.length < 6) {
            _error.value = "Password must be at least 6 characters"
            return
        }

        if (_password.value != _confirmPassword.value) {
            _error.value = "Passwords do not match"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val result = signupUserUseCase(_username.value.trim(), _password.value)
                _isLoading.value = false
                
                if (result.isSuccess) {
                    _signupSuccess.value = true
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Signup failed. Please try again."
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _error.value = "An error occurred: ${e.message}"
            }
        }
    }
}
