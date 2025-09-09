package com.example.googlesheetstelegramapp.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SheetData(
    val id: String,
    val title: String,
    val rows: List<List<String>> = emptyList(),
    val lastUpdated: Long = System.currentTimeMillis()
) : Parcelable

@Parcelize
data class SheetRow(
    val cells: List<String>
) : Parcelable