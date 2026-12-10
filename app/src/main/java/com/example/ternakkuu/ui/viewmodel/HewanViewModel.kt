package com.example.ternakkuu.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakkuu.data.model.Hewan
import com.example.ternakkuu.data.repository.TernakRepository
import kotlinx.coroutines.launch

data class HewanUiState(
    val items: List<Hewan> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val actionSuccess: Boolean = false
)

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {
    var uiState by mutableStateOf(HewanUiState())
        private set

    fun loadHewan() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getAllHewan()
                .onSuccess { list ->
                    uiState = uiState.copy(isLoading = false, items = list)
                }
                .onFailure { throwable ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Gagal memuat data"
                    )
                }
        }
    }

    fun saveHewan(
        id: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val hargaInt = hargaText.trim().toIntOrNull()
        val normalizedStatus = status.trim().lowercase()

        if (nama.isBlank() || jenis.isBlank() || hargaInt == null || hargaInt < 0) {
            uiState = uiState.copy(errorMessage = "Nama, jenis, dan harga (angka bulat) wajib diisi")
            return
        }

        if (normalizedStatus !in listOf("tersedia", "terjual")) {
            uiState = uiState.copy(errorMessage = "Status harus 'tersedia' atau 'terjual'")
            return
        }

        val payload = Hewan(
            id = id,
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggal_lahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaInt,
            status = normalizedStatus
        )

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, actionSuccess = false)
            val result = if (id == null) {
                repository.createHewan(payload)
            } else {
                repository.updateHewan(id, payload)
            }

            result
                .onSuccess {
                    uiState = uiState.copy(isSaving = false, actionSuccess = true)
                    loadHewan()
                }
                .onFailure { throwable ->
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = throwable.message ?: "Gagal menyimpan data"
                    )
                }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.deleteHewan(id)
                .onSuccess {
                    loadHewan()
                }
                .onFailure { throwable ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Gagal menghapus data"
                    )
                }
        }
    }

    fun consumeActionSuccess() {
        uiState = uiState.copy(actionSuccess = false)
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }
}