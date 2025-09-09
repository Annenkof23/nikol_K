package com.example.googlesheetstelegramapp.data.repository

import com.example.googlesheetstelegramapp.data.model.User
import com.example.googlesheetstelegramapp.data.model.UserValidationResult
import kotlinx.coroutines.flow.Flow

interface PhoneAuthRepository {
    suspend fun validateUser(phoneNumber: String): Result<UserValidationResult>
    fun getCurrentUser(): Flow<User?>
    suspend fun logout()
    fun isUserLoggedIn(): Flow<Boolean>
}