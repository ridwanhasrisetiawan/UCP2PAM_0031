package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.ServiceLocator
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiResult
import com.example.ternakku.util.parseHarga
import kotlinx.coroutines.launch

data class HewanFormState(
    val isEdit: Boolean = false,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

class HewanFormViewModel : ViewModel() {

    private val repository = ServiceLocator.hewanRepository

    var uiState by mutableStateOf(HewanFormState())
        private set

    /** id = 0 berarti tambah data baru. */
    fun load(id: Int) {
        if (id == 0) {
            uiState = HewanFormState(isEdit = false)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isEdit = true, loading = true, error = null)
            when (val result = repository.getById(id)) {
                is ApiResult.Success -> uiState = uiState.copy(
                    loading = false,
                    nama = result.data.nama,
                    jenis = result.data.jenis,
                    tanggalLahir = result.data.tanggalLahir.orEmpty(),
                    harga = result.data.harga.toString(),
                    status = result.data.status,
                )
                is ApiResult.Error -> uiState = uiState.copy(loading = false, error = result.message)
            }
        }
    }

    fun onNamaChange(value: String) { uiState = uiState.copy(nama = value) }
    fun onJenisChange(value: String) { uiState = uiState.copy(jenis = value) }
    fun onTanggalChange(value: String) { uiState = uiState.copy(tanggalLahir = value) }
    fun onHargaChange(value: String) { uiState = uiState.copy(harga = value.filter { it.isDigit() }) }
    fun onStatusChange(value: String) { uiState = uiState.copy(status = value) }
    fun consumeError() { uiState = uiState.copy(error = null) }

    fun save(id: Int) {
        val state = uiState
        val hargaValue = parseHarga(state.harga)

        val validationError = when {
            state.nama.isBlank() -> "Nama hewan wajib diisi"
            state.jenis.isBlank() -> "Jenis hewan wajib diisi"
            hargaValue == null || hargaValue <= 0 -> "Harga harus berupa angka lebih dari 0"
            state.tanggalLahir.isNotBlank() && !Regex("""\d{4}-\d{2}-\d{2}""").matches(state.tanggalLahir) ->
                "Format tanggal lahir harus YYYY-MM-DD"
            else -> null
        }

        if (validationError != null) {
            uiState = uiState.copy(error = validationError)
            return
        }

        val body = HewanRequest(
            nama = state.nama.trim(),
            jenis = state.jenis.trim(),
            tanggalLahir = state.tanggalLahir.ifBlank { null },
            harga = hargaValue!!,
            status = state.status,
        )

        viewModelScope.launch {
            uiState = uiState.copy(saving = true, error = null)
            val result = if (id == 0) repository.create(body) else repository.update(id, body)
            when (result) {
                is ApiResult.Success -> uiState = uiState.copy(saving = false, saved = true)
                is ApiResult.Error -> uiState = uiState.copy(saving = false, error = result.message)
            }
        }
    }

    fun consumeSaved() { uiState = uiState.copy(saved = false) }
}
