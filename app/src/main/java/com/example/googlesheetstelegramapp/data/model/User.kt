package com.example.googlesheetstelegramapp.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val phoneNumber: String,
    val name: String? = null,
    val isPaid: Boolean = false,
    val rowIndex: Int = -1
) : Parcelable

@Parcelize
data class UserValidationResult(
    val isValid: Boolean,
    val user: User? = null,
    val error: String? = null
) : Parcelable