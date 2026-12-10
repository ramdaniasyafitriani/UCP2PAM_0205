package com.example.ternakkuu.data.model

data class Hewan(
    val id: Int? = null,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: List<Hewan>? = null
)

data class HewanSingleResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: Hewan? = null
)

data class BaseResponse(
    val success: Boolean? = null,
    val message: String? = null
)