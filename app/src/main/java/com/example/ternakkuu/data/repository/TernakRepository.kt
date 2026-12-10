package com.example.ternakkuu.data.repository

import com.example.ternakkuu.data.local.TokenManager
import com.example.ternakkuu.data.model.Hewan
import com.example.ternakkuu.data.model.LoginRequest
import com.example.ternakkuu.data.remote.ApiService

class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) 