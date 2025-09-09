package com.example.googlesheetstelegramapp.data.repository.impl

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.googlesheetstelegramapp.data.model.User
import com.example.googlesheetstelegramapp.data.model.UserValidationResult
import com.example.googlesheetstelegramapp.data.repository.GoogleSheetsRepository
import com.example.googlesheetstelegramapp.data.repository.PhoneAuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PhoneAuthRepositoryImpl(
    private val context: Context,
    private val googleSheetsRepository: GoogleSheetsRepository
) : PhoneAuthRepository {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "phone_auth")

    companion object {
        private val USER_PHONE_KEY = stringPreferencesKey("user_phone")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_PAID_KEY = booleanPreferencesKey("user_paid")
        private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
    }

    override suspend fun validateUser(phoneNumber: String): Result<UserValidationResult> {
        return try {
            // Нормализуем номер телефона
            val normalizedPhone = normalizePhoneNumber(phoneNumber)
            
            // Проверяем пользователя в Google Sheets
            val userResult = googleSheetsRepository.validateUserInSheet(normalizedPhone)
            
            userResult.onSuccess { user ->
                if (user == null) {
                    return Result.success(
                        UserValidationResult(
                            isValid = false,
                            error = "Пользователь с таким номером телефона не найден"
                        )
                    )
                }
                
                if (!user.isPaid) {
                    return Result.success(
                        UserValidationResult(
                            isValid = false,
                            error = "Доступ заблокирован. Статус оплаты: не оплачен"
                        )
                    )
                }
                
                // Сохраняем данные пользователя
                saveUserData(user)
                
                return Result.success(
                    UserValidationResult(
                        isValid = true,
                        user = user
                    )
                )
            }.onFailure { error ->
                return Result.success(
                    UserValidationResult(
                        isValid = false,
                        error = "Ошибка проверки пользователя: ${error.message}"
                    )
                )
            }
            
            Result.success(
                UserValidationResult(
                    isValid = false,
                    error = "Неизвестная ошибка"
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUser(): Flow<User?> {
        return context.dataStore.data.map { preferences ->
            val isLoggedIn = preferences[IS_LOGGED_IN_KEY] ?: false
            if (!isLoggedIn) return@map null
            
            User(
                phoneNumber = preferences[USER_PHONE_KEY] ?: "",
                name = preferences[USER_NAME_KEY],
                isPaid = preferences[USER_PAID_KEY] ?: false
            )
        }
    }

    override suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    override fun isUserLoggedIn(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[IS_LOGGED_IN_KEY] ?: false
        }
    }

    private suspend fun saveUserData(user: User) {
        context.dataStore.edit { preferences ->
            preferences[USER_PHONE_KEY] = user.phoneNumber
            preferences[USER_NAME_KEY] = user.name ?: ""
            preferences[USER_PAID_KEY] = user.isPaid
            preferences[IS_LOGGED_IN_KEY] = true
        }
    }

    private fun normalizePhoneNumber(phoneNumber: String): String {
        // Удаляем все символы кроме цифр
        val digitsOnly = phoneNumber.replace(Regex("[^0-9]"), "")
        
        // Если номер начинается с 8, заменяем на +7
        return if (digitsOnly.startsWith("8") && digitsOnly.length == 11) {
            "+7${digitsOnly.substring(1)}"
        } else if (digitsOnly.startsWith("7") && digitsOnly.length == 11) {
            "+$digitsOnly"
        } else if (digitsOnly.startsWith("+7") && digitsOnly.length == 12) {
            digitsOnly
        } else {
            // Если номер не соответствует российскому формату, возвращаем как есть
            phoneNumber
        }
    }
}