package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// ---------- AUTH ----------

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class UserDto(
    val id: String,
    val username: String,
)

/** Response POST /auth/login -> { message, token, user } */
data class LoginResponse(
    val message: String?,
    val token: String,
    val user: UserDto,
)

/** Response POST /auth/register -> { message, data } */
data class RegisterResponse(
    val message: String?,
    val data: UserDto?,
)

// ---------- HEWAN (KATALOG) ----------

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Long,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Long,
    val status: String,
)

/** Response GET /hewan -> { success, message, data: [ ... ] } */
data class HewanListResponse(
    val success: Boolean?,
    val message: String?,
    val data: List<Hewan>?,
)

/** Response GET/POST/PUT /hewan -> { success, message, data: { ... } } */
data class HewanResponse(
    val success: Boolean?,
    val message: String?,
    val data: Hewan?,
)

/** Response DELETE /hewan/:id -> { success, message } */
data class MessageResponse(
    val success: Boolean?,
    val message: String?,
)
