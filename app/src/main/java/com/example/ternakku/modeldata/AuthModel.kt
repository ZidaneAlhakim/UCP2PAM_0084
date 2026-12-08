package com.example.ternakku.modeldata

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserInfo(
    val id: String,
    val username: String,
    val email: String? = null
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserInfo
)

data class RegisterResponse(
    val message: String,
    val data: UserInfo? = null
)

data class ErrorResponse(
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

data class ValidationErrorItem(
    @SerializedName("msg") val message: String
)