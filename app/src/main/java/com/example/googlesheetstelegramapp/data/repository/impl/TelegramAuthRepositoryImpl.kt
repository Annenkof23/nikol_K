package com.example.googlesheetstelegramapp.data.repository.impl

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.googlesheetstelegramapp.data.model.User
import com.example.googlesheetstelegramapp.data.repository.TelegramAuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class TelegramAuthRepositoryImpl(
    private val context: Context
) : TelegramAuthRepository {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "telegram_auth")

    companion object {
        private val USER_ID_KEY = longPreferencesKey("user_id")
        private val USER_FIRST_NAME_KEY = stringPreferencesKey("user_first_name")
        private val USER_LAST_NAME_KEY = stringPreferencesKey("user_last_name")
        private val USER_USERNAME_KEY = stringPreferencesKey("user_username")
        private val USER_PHOTO_URL_KEY = stringPreferencesKey("user_photo_url")
        private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
        
        // В реальном приложении этот токен должен быть получен от Telegram
        private const val BOT_TOKEN = "YOUR_BOT_TOKEN_HERE"
    }

    override suspend fun authenticateWithTelegram(telegramData: String): Result<User> {
        return try {
            val jsonData = JSONObject(telegramData)
            
            // Проверяем подпись данных (в реальном приложении)
            // val isValid = verifyTelegramData(telegramData, BOT_TOKEN)
            // if (!isValid) return Result.failure(Exception("Invalid Telegram data"))
            
            val user = User(
                id = jsonData.getLong("id"),
                firstName = jsonData.getString("first_name"),
                lastName = jsonData.optString("last_name").takeIf { it.isNotEmpty() },
                username = jsonData.optString("username").takeIf { it.isNotEmpty() },
                photoUrl = jsonData.optString("photo_url").takeIf { it.isNotEmpty() }
            )
            
            // Сохраняем данные пользователя
            context.dataStore.edit { preferences ->
                preferences[USER_ID_KEY] = user.id
                preferences[USER_FIRST_NAME_KEY] = user.firstName
                user.lastName?.let { preferences[USER_LAST_NAME_KEY] = it }
                user.username?.let { preferences[USER_USERNAME_KEY] = it }
                user.photoUrl?.let { preferences[USER_PHOTO_URL_KEY] = it }
                preferences[IS_LOGGED_IN_KEY] = true
            }
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUser(): Flow<User?> {
        return context.dataStore.data.map { preferences ->
            val isLoggedIn = preferences[IS_LOGGED_IN_KEY] ?: false
            if (!isLoggedIn) return@map null
            
            User(
                id = preferences[USER_ID_KEY] ?: 0L,
                firstName = preferences[USER_FIRST_NAME_KEY] ?: "",
                lastName = preferences[USER_LAST_NAME_KEY],
                username = preferences[USER_USERNAME_KEY],
                photoUrl = preferences[USER_PHOTO_URL_KEY]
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

    private fun verifyTelegramData(data: String, botToken: String): Boolean {
        return try {
            val jsonData = JSONObject(data)
            val hash = jsonData.optString("hash")
            if (hash.isEmpty()) return false
            
            jsonData.remove("hash")
            
            val dataCheckString = jsonData.keys().asSequence()
                .sorted()
                .map { key -> "$key=${jsonData[key]}" }
                .joinToString("\n")
            
            val secretKey = MessageDigest.getInstance("SHA-256")
                .digest(botToken.toByteArray())
            
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(secretKey, "HmacSHA256"))
            val calculatedHash = Base64.encodeToString(
                mac.doFinal(dataCheckString.toByteArray()),
                Base64.NO_WRAP
            )
            
            calculatedHash == hash
        } catch (e: Exception) {
            false
        }
    }
}