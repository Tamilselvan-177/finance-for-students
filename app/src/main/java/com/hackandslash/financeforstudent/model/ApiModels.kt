package com.hackandslash.financeforstudent.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val access: String,
    val refresh: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val phone: String,
    @SerializedName("course_years") val courseYears: Int,
    @SerializedName("current_year") val currentYear: Int,
    @SerializedName("monthly_income") val monthlyIncome: Int
)

data class RegisterResponse(
    val id: Int,
    val email: String,
    val name: String? = null
)
