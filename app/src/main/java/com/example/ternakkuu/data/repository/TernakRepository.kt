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

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful) {
                Result.success(response.body()?.data.orEmpty())
            } else if (response.code() == 401 || response.code() == 403) {
                Result.failure(Exception("Akses ditolak (${response.code()}). Silakan login ulang."))
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat data (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(hewan: Hewan): Result<Hewan> {
        return try {
            val response = apiService.createHewan(hewan)
            val created = response.body()?.data
            if (response.isSuccessful && created != null) {
                Result.success(created)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menambah hewan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, hewan: Hewan): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, hewan)
            val updated = response.body()?.data
            if (response.isSuccessful && updated != null) {
                Result.success(updated)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mengubah hewan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus hewan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    fun logout() {
        tokenManager.clearToken()
    }

    fun hasToken(): Boolean = !tokenManager.getToken().isNullOrBlank()
}