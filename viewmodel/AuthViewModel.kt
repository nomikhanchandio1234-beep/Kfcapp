package com.nadeem.kfcapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadeem.kfcapp.data.model.User
import com.nadeem.kfcapp.data.repository.AuthResult
import com.nadeem.kfcapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: UserRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            _currentUser.value = repository.currentUser()
        }
    }

    val isLoggedIn: Boolean get() = _currentUser.value != null

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Please fill in all fields"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.login(email, password)) {
                is AuthResult.Success -> {
                    _currentUser.value = result.user
                    _errorMessage.value = null
                    onSuccess()
                }
                is AuthResult.Error -> _errorMessage.value = result.message
            }
            _isLoading.value = false
        }
    }

    fun signup(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        when {
            name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank() ->
                _errorMessage.value = "Please fill in all fields"
            !email.contains("@") || !email.contains(".") ->
                _errorMessage.value = "Enter a valid email"
            phone.length < 10 ->
                _errorMessage.value = "Phone number must be at least 10 digits"
            password.length < 6 ->
                _errorMessage.value = "Password must be at least 6 characters"
            password != confirmPassword ->
                _errorMessage.value = "Passwords do not match"
            else -> viewModelScope.launch {
                _isLoading.value = true
                when (val result = repository.signup(name, email, phone, password)) {
                    is AuthResult.Success -> {
                        _currentUser.value = result.user
                        _errorMessage.value = null
                        onSuccess()
                    }
                    is AuthResult.Error -> _errorMessage.value = result.message
                }
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    class Factory(private val repository: UserRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}
