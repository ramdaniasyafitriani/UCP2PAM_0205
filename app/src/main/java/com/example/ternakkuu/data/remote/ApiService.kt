package com.example.ternakkuu.data.remote

import com.example.ternakkuu.data.model.AuthResponse
import com.example.ternakkuu.data.model.BaseResponse
import com.example.ternakkuu.data.model.Hewan
import com.example.ternakkuu.data.model.HewanListResponse
import com.example.ternakkuu.data.model.HewanSingleResponse
import com.example.ternakkuu.data.model.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanSingleResponse>

    @POST("hewan")
    suspend fun createHewan(@Body request: Hewan): Response<HewanSingleResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body request: Hewan): Response<HewanSingleResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<BaseResponse>
}