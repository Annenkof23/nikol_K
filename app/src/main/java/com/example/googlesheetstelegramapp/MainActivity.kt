package com.example.googlesheetstelegramapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.googlesheetstelegramapp.data.repository.impl.GoogleSheetsRepositoryImpl
import com.example.googlesheetstelegramapp.data.repository.impl.PhoneAuthRepositoryImpl
import com.example.googlesheetstelegramapp.ui.screen.DataScreen
import com.example.googlesheetstelegramapp.ui.screen.LoginScreen
import com.example.googlesheetstelegramapp.ui.theme.GoogleSheetsTelegramAppTheme
import com.example.googlesheetstelegramapp.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    
    private val viewModel: MainViewModel by viewModels {
        val googleSheetsRepository = GoogleSheetsRepositoryImpl(this)
        MainViewModelFactory(
            PhoneAuthRepositoryImpl(this, googleSheetsRepository),
            googleSheetsRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            GoogleSheetsTelegramAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    
    when {
        uiState.isLoggedIn && currentUser != null -> {
            DataScreen(
                user = currentUser,
                sheetData = uiState.sheetData,
                isLoading = uiState.isLoading,
                error = uiState.error,
                onLogout = { viewModel.logout() },
                onRefresh = { viewModel.refreshData() },
                onClearError = { viewModel.clearError() }
            )
        }
        else -> {
            LoginScreen(
                onLoginClick = { phoneNumber ->
                    viewModel.loginWithPhone(phoneNumber)
                },
                isLoading = uiState.isLoading,
                error = uiState.error
            )
        }
    }
}