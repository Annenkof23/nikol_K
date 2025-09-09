package com.example.googlesheetstelegramapp.data.repository

import com.example.googlesheetstelegramapp.data.model.SheetData
import kotlinx.coroutines.flow.Flow

interface GoogleSheetsRepository {
    suspend fun getSheetData(spreadsheetId: String, range: String): Result<SheetData>
    fun getCachedSheetData(spreadsheetId: String): Flow<SheetData?>
    suspend fun refreshSheetData(spreadsheetId: String, range: String)
    suspend fun clearCache()
}