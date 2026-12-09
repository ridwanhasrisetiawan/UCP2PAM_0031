package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiResult
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.apiCall

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): ApiResult<List<Hewan>> = apiCall {
        api.getHewan().data.orEmpty()
    }

    suspend fun getById(id: Int): ApiResult<Hewan> = apiCall {
        api.getHewanById(id).data ?: throw IllegalStateException("Data hewan tidak ditemukan")
    }

    suspend fun create(body: HewanRequest): ApiResult<String> = apiCall {
        api.createHewan(body).message ?: "Data berhasil ditambahkan"
    }

    suspend fun update(id: Int, body: HewanRequest): ApiResult<String> = apiCall {
        api.updateHewan(id, body).message ?: "Data berhasil diubah"
    }

    suspend fun delete(id: Int): ApiResult<String> = apiCall {
        api.deleteHewan(id).message ?: "Data berhasil dihapus"
    }
}
