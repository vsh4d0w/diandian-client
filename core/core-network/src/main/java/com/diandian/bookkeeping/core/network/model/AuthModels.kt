package com.diandian.bookkeeping.core.network.model

data class RegisterRequest(
    val username: String,
    val phone: String,
    val password: String,
)

data class LoginRequest(
    val username: String,
    val password: String,
)

data class RefreshRequest(
    val refreshToken: String,
)

data class AuthResponse(
    val username: String,
    val phone: String,
    val uid: String,
    val token: String,
    val marked: Boolean = false,
    val refreshToken: String? = null,
)
