package com.example.cafe_management_app.ui.login

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoginViewModel(
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    companion object {
        private const val PREFS_NAME = "cafe_admin_prefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_ADMIN_USERNAME = "admin_username"
        private const val KEY_ADMIN_PASSWORD = "admin_password"
        
        // Default admin credentials
        const val DEFAULT_ADMIN_USERNAME = "admin"
        const val DEFAULT_ADMIN_PASSWORD = "admin123"
    }

    init {
        checkLoginStatus()
    }

    private fun checkLoginStatus() {
        val isLoggedIn = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
        if (isLoggedIn) {
            _uiState.value = _uiState.value.copy(isLoggedIn = true)
        }
    }

    fun updateUsername(username: String) {
        _uiState.value = _uiState.value.copy(username = username, errorMessage = null)
    }

    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password, errorMessage = null)
    }

    fun login(onSuccess: () -> Unit) {
        val state = _uiState.value
        val username = state.username.trim()
        val password = state.password

        if (username.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Please enter username")
            return
        }

        if (password.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Please enter password")
            return
        }

        _uiState.value = state.copy(isLoading = true, errorMessage = null)

        // Get stored credentials or use defaults
        val storedUsername = sharedPreferences.getString(KEY_ADMIN_USERNAME, DEFAULT_ADMIN_USERNAME) ?: DEFAULT_ADMIN_USERNAME
        val storedPassword = sharedPreferences.getString(KEY_ADMIN_PASSWORD, DEFAULT_ADMIN_PASSWORD) ?: DEFAULT_ADMIN_PASSWORD

        if (username == storedUsername && password == storedPassword) {
            // Save login state
            sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply()
            _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true, errorMessage = null)
            onSuccess()
        } else {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "Invalid username or password"
            )
        }
    }

    fun logout() {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
        _uiState.value = LoginUiState(isLoggedIn = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    class Factory(private val context: Context) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                val prefs = context.getSharedPreferences(LoginViewModel.PREFS_NAME, Context.MODE_PRIVATE)
                return LoginViewModel(prefs) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
