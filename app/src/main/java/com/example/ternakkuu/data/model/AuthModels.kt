package com.example.ternakkuu.data.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserInfo(
    val id: String? = null,
    val username: String? = null
)

data class AuthResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserInfo? = null
)