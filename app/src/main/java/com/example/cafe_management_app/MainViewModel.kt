package com.example.cafe_management_app

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(private val context: Context) : ViewModel() {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        "cafe_admin_prefs",
        Context.MODE_PRIVATE
    )

    private val _isLoggedIn = MutableStateFlow(checkLoginStatus())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _showLogin = MutableStateFlow(!checkLoginStatus())
    val showLogin: StateFlow<Boolean> = _showLogin.asStateFlow()

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"

        fun isUserLoggedIn(context: Context): Boolean {
            val prefs = context.getSharedPreferences("cafe_admin_prefs", Context.MODE_PRIVATE)
            return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        }

        fun logout(context: Context) {
            val prefs = context.getSharedPreferences("cafe_admin_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
        }
    }

    private fun checkLoginStatus(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun onLoginSuccess() {
        _showLogin.value = false
        _isLoggedIn.value = true
    }

    fun onLogout() {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
        _showLogin.value = true
        _isLoggedIn.value = false
    }

    class Factory(private val context: Context) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
