package com.example.googlesheetstelegramapp.data.repository.impl

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.googlesheetstelegramapp.data.model.SheetData
import com.example.googlesheetstelegramapp.data.repository.GoogleSheetsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class GoogleSheetsRepositoryImpl(
    private val context: Context
) : GoogleSheetsRepository {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sheets_cache")

    companion object {
        // В реальном приложении эти данные должны быть получены через OAuth
        private const val API_KEY = "YOUR_GOOGLE_SHEETS_API_KEY"
        private const val SPREADSHEET_ID = "1OXH4mDRu2Su0rd_9JPiFCKpZqvJBnQzKufMVR7UVEL0"
        private const val BASE_URL = "https://sheets.googleapis.com/v4/spreadsheets"
        private const val USER_SHEET_RANGE = "user!A:D" // Столбцы A, B, C, D
    }

    override suspend fun getSheetData(spreadsheetId: String, range: String): Result<SheetData> {
        return try {
            val url = "$BASE_URL/$spreadsheetId/values/$range?key=$API_KEY"
            val connection = URL(url).openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = connection.inputStream
                val reader = BufferedReader(InputStreamReader(inputStream))
                val response = reader.readText()
                reader.close()
                
                val jsonResponse = JSONObject(response)
                val values = jsonResponse.getJSONArray("values")
                
                val rows = mutableListOf<List<String>>()
                for (i in 0 until values.length()) {
                    val row = values.getJSONArray(i)
                    val cells = mutableListOf<String>()
                    for (j in 0 until row.length()) {
                        cells.add(row.getString(j))
                    }
                    rows.add(cells)
                }
                
                val sheetData = SheetData(
                    id = spreadsheetId,
                    title = "Sheet Data",
                    rows = rows
                )
                
                // Кэшируем данные
                cacheSheetData(sheetData)
                
                Result.success(sheetData)
            } else {
                Result.failure(Exception("HTTP Error: $responseCode"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCachedSheetData(spreadsheetId: String): Flow<SheetData?> {
        return context.dataStore.data.map { preferences ->
            val cachedData = preferences[stringPreferencesKey("sheet_$spreadsheetId")]
            if (cachedData != null) {
                try {
                    val json = JSONObject(cachedData)
                    val rowsArray = json.getJSONArray("rows")
                    val rows = mutableListOf<List<String>>()
                    
                    for (i in 0 until rowsArray.length()) {
                        val rowArray = rowsArray.getJSONArray(i)
                        val cells = mutableListOf<String>()
                        for (j in 0 until rowArray.length()) {
                            cells.add(rowArray.getString(j))
                        }
                        rows.add(cells)
                    }
                    
                    SheetData(
                        id = json.getString("id"),
                        title = json.getString("title"),
                        rows = rows,
                        lastUpdated = json.getLong("lastUpdated")
                    )
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
        }
    }

    override suspend fun refreshSheetData(spreadsheetId: String, range: String) {
        getSheetData(spreadsheetId, range)
    }

    override suspend fun getUserData(): Result<List<List<String>>> {
        return try {
            val url = "$BASE_URL/$SPREADSHEET_ID/values/$USER_SHEET_RANGE?key=$API_KEY"
            val connection = URL(url).openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = connection.inputStream
                val reader = BufferedReader(InputStreamReader(inputStream))
                val response = reader.readText()
                reader.close()
                
                val jsonResponse = JSONObject(response)
                val values = jsonResponse.getJSONArray("values")
                
                val rows = mutableListOf<List<String>>()
                for (i in 0 until values.length()) {
                    val row = values.getJSONArray(i)
                    val cells = mutableListOf<String>()
                    for (j in 0 until row.length()) {
                        cells.add(row.getString(j))
                    }
                    rows.add(cells)
                }
                
                Result.success(rows)
            } else {
                Result.failure(Exception("HTTP Error: $responseCode"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun validateUserInSheet(phoneNumber: String): Result<User?> {
        return try {
            val userDataResult = getUserData()
            userDataResult.onSuccess { rows ->
                // Ищем пользователя по номеру телефона в столбце B (индекс 1)
                for ((index, row) in rows.withIndex()) {
                    if (row.size > 1) {
                        val phoneInSheet = row[1].trim() // Столбец B
                        if (phoneInSheet == phoneNumber.trim()) {
                            // Проверяем статус оплаты в столбце D (индекс 3)
                            val paymentStatus = if (row.size > 3) row[3].trim().lowercase() else ""
                            val isPaid = paymentStatus == "оплачен" || paymentStatus == "paid"
                            
                            val name = if (row.isNotEmpty()) row[0] else null
                            
                            val user = User(
                                phoneNumber = phoneNumber,
                                name = name,
                                isPaid = isPaid,
                                rowIndex = index
                            )
                            
                            return Result.success(user)
                        }
                    }
                }
                // Пользователь не найден
                return Result.success(null)
            }.onFailure { error ->
                return Result.failure(error)
            }
            
            Result.success(null)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCache() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    private suspend fun cacheSheetData(sheetData: SheetData) {
        context.dataStore.edit { preferences ->
            val json = JSONObject().apply {
                put("id", sheetData.id)
                put("title", sheetData.title)
                put("lastUpdated", sheetData.lastUpdated)
                put("rows", JSONArray().apply {
                    sheetData.rows.forEach { row ->
                        put(JSONArray().apply {
                            row.forEach { cell ->
                                put(cell)
                            }
                        })
                    }
                })
            }
            preferences[stringPreferencesKey("sheet_${sheetData.id}")] = json.toString()
        }
    }
}