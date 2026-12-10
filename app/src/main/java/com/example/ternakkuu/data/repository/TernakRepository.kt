package com.example.ternakkuu.data.repository

import com.example.ternakkuu.data.local.TokenManager
import com.example.ternakkuu.data.model.Hewan
import com.example.ternakkuu.data.model.LoginRequest
import com.example.ternakkuu.data.remote.ApiService

class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            val body = response.body()
            if (response.isSuccessful && !body?.token.isNullOrBlank()) {
                tokenManager.saveToken(body.token)
                Result.success(body.token)
            } else {
                Result.failure(Exception(body?.message ?: "Login gagal (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
        }
    }
