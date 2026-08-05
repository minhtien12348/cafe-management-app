package com.example.cafe_management_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import com.example.cafe_management_app.data.repository.CafeRepository
import com.example.cafe_management_app.navigation.CafeNavHost
import com.example.cafe_management_app.ui.login.LoginScreen
import com.example.cafe_management_app.ui.login.LoginViewModel
import com.example.cafe_management_app.ui.theme.Cafe_Management_AppTheme
import com.example.cafe_management_app.ui.theme.CoffeePrimary

class MainActivity : ComponentActivity() {

    private lateinit var repository: CafeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        repository = CafeRepository((application as CafeApplication).database)

        setContent {
            Cafe_Management_AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colors.background
                ) {
                    MainApp(repository = repository)
                }
            }
        }
    }
}

@Composable
fun MainApp(repository: CafeRepository) {
    val context = LocalContext.current
    val applicationContext = context.applicationContext

    // Create ViewModels using remember
    val mainViewModel = remember {
        ViewModelProvider(
            context as ComponentActivity,
            MainViewModel.Factory(applicationContext)
        )[MainViewModel::class.java]
    }

    val showLogin by mainViewModel.showLogin.collectAsState()

    if (showLogin) {
        val loginViewModel = remember {
            ViewModelProvider(
                context as ComponentActivity,
                LoginViewModel.Factory(applicationContext)
            )[LoginViewModel::class.java]
        }
        
        LoginScreen(
            viewModel = loginViewModel,
            onLoginSuccess = {
                mainViewModel.onLoginSuccess()
            }
        )
    } else {
        CafeNavHost(
            repository = repository,
            onLogout = {
                mainViewModel.onLogout()
            }
        )
    }
}
