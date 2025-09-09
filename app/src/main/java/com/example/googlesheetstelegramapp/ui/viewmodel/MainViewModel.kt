package com.example.googlesheetstelegramapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.googlesheetstelegramapp.data.model.SheetData
import com.example.googlesheetstelegramapp.data.model.User
import com.example.googlesheetstelegramapp.data.repository.GoogleSheetsRepository
import com.example.googlesheetstelegramapp.data.repository.TelegramAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val telegramAuthRepository: TelegramAuthRepository,
    private val googleSheetsRepository: GoogleSheetsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        observeUserState()
    }

    private fun observeUserState() {
        viewModelScope.launch {
            telegramAuthRepository.getCurrentUser().collect { user ->
                _currentUser.value = user
                _uiState.value = _uiState.value.copy(
                    isLoggedIn = user != null,
                    isLoading = false
                )
            }
        }
    }

    fun loginWithTelegram(telegramData: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            telegramAuthRepository.authenticateWithTelegram(telegramData)
                .onSuccess { user ->
                    _currentUser.value = user
                    _uiState.value = _uiState.value.copy(
                        isLoggedIn = true,
                        isLoading = false
                    )
                    loadSheetData()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            telegramAuthRepository.logout()
            _currentUser.value = null
            _uiState.value = _uiState.value.copy(
                isLoggedIn = false,
                sheetData = null
            )
        }
    }

    fun loadSheetData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // В реальном приложении spreadsheetId и range должны быть настраиваемыми
            val spreadsheetId = "YOUR_SPREADSHEET_ID"
            val range = "Sheet1!A1:Z100"
            
            googleSheetsRepository.getSheetData(spreadsheetId, range)
                .onSuccess { sheetData ->
                    _uiState.value = _uiState.value.copy(
                        sheetData = sheetData,
                        isLoading = false
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
        }
    }

    fun refreshData() {
        loadSheetData()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class MainUiState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val sheetData: SheetData? = null,
    val error: String? = null
)