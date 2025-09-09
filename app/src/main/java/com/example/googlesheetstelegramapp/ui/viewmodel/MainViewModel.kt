package com.example.googlesheetstelegramapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.googlesheetstelegramapp.data.model.SheetData
import com.example.googlesheetstelegramapp.data.model.User
import com.example.googlesheetstelegramapp.data.repository.GoogleSheetsRepository
import com.example.googlesheetstelegramapp.data.repository.PhoneAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val phoneAuthRepository: PhoneAuthRepository,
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
            phoneAuthRepository.getCurrentUser().collect { user ->
                _currentUser.value = user
                _uiState.value = _uiState.value.copy(
                    isLoggedIn = user != null,
                    isLoading = false
                )
            }
        }
    }

    fun loginWithPhone(phoneNumber: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            phoneAuthRepository.validateUser(phoneNumber)
                .onSuccess { validationResult ->
                    if (validationResult.isValid && validationResult.user != null) {
                        _currentUser.value = validationResult.user
                        _uiState.value = _uiState.value.copy(
                            isLoggedIn = true,
                            isLoading = false
                        )
                        loadSheetData()
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = validationResult.error ?: "Ошибка авторизации"
                        )
                    }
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
            phoneAuthRepository.logout()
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
            
            // Загружаем данные из листа "user"
            val spreadsheetId = "1OXH4mDRu2Su0rd_9JPiFCKpZqvJBnQzKufMVR7UVEL0"
            val range = "user!A:Z" // Загружаем все данные из листа user
            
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