package com.example.googlesheetstelegramapp.data.repository

import com.example.googlesheetstelegramapp.data.model.User
import kotlinx.coroutines.flow.Flow

interface TelegramAuthRepository {
    suspend fun authenticateWithTelegram(telegramData: String): Result<User>
    fun getCurrentUser(): Flow<User?>
    suspend fun logout()
    fun isUserLoggedIn(): Flow<Boolean>
}