package com.example.notesapp.authentication




import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.authentication.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(
                errorMessage = "Please fill in all fields"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                repository.login(email.trim(), password)
                _uiState.value = AuthUiState()
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    errorMessage = e.localizedMessage ?: "Login failed"
                )
            }
        }
    }

    fun signup(
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        if (email.isBlank() || password.isBlank() ||
            confirmPassword.isBlank()
        ) {
            _uiState.value = AuthUiState(
                errorMessage = "Please fill in all fields"
            )
            return
        }

        if (password.length < 6) {
            _uiState.value = AuthUiState(
                errorMessage = "Password must be at least 6 characters"
            )
            return
        }

        if (password != confirmPassword) {
            _uiState.value = AuthUiState(
                errorMessage = "Passwords do not match"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                repository.signup(email.trim(), password)
                _uiState.value = AuthUiState()
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    errorMessage = e.localizedMessage ?: "Signup failed"
                )
            }
        }
    }
}
