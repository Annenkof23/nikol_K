package com.example.googlesheetstelegramapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.googlesheetstelegramapp.data.repository.GoogleSheetsRepository
import com.example.googlesheetstelegramapp.data.repository.PhoneAuthRepository

class MainViewModelFactory(
    private val phoneAuthRepository: PhoneAuthRepository,
    private val googleSheetsRepository: GoogleSheetsRepository
) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(phoneAuthRepository, googleSheetsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}