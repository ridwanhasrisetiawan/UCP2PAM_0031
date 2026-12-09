package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.UserDto
import com.example.ternakku.data.remote.ApiResult
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.apiCall

class AuthRepository(
    private val api: ApiService,
    private val session: SessionManager,
) {

    suspend fun login(email: String, password: String): ApiResult<UserDto> = apiCall {
        val response = api.login(LoginRequest(email.trim(), password))
        // Token disimpan ke DataStore + TokenHolder sebelum halaman berikutnya dibuka.
        session.save(
            token = response.token,
            userId = response.user.id,
            username = response.user.username,
        )
        response.user
    }

    suspend fun register(username: String, email: String, password: String): ApiResult<String> = apiCall {
        val response = api.register(
            RegisterRequest(
                username = username.trim(),
                email = email.trim(),
                password = password,
            )
        )
        response.message ?: "Registrasi berhasil"
    }

    suspend fun logout() {
        session.clear()
    }
}
