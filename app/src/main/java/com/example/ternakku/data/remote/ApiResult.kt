package com.example.ternakku.data.remote

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

/** Hasil pemanggilan API yang sudah dinormalisasi. */
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val message: String) : ApiResult<Nothing>
}

/**
 * Membungkus pemanggilan API:
 * - HttpException  -> pesan error dari backend (field "message" / "errors")
 * - IOException    -> masalah jaringan (backend belum jalan / URL salah)
 */
suspend fun <T> apiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (error: HttpException) {
        ApiResult.Error(parseHttpError(error))
    } catch (error: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend sudah berjalan.")
    } catch (error: Exception) {
        ApiResult.Error(error.message ?: "Terjadi kesalahan tidak terduga")
    }
}

private fun parseHttpError(error: HttpException): String {
    val raw = runCatching { error.response()?.errorBody()?.string() }.getOrNull()

    if (!raw.isNullOrBlank()) {
        val parsed = runCatching {
            val json = JsonParser.parseString(raw).asJsonObject
            when {
                json.has("message") -> json.get("message").asString
                json.has("errors") -> json.get("errors").asJsonArray.joinToString(", ") {
                    it.asJsonObject.get("msg").asString
                }
                else -> null
            }
        }.getOrNull()

        if (!parsed.isNullOrBlank()) return parsed
    }

    return when (error.code()) {
        400 -> "Data yang dikirim tidak valid"
        401 -> "Akses ditolak, token tidak ada. Silakan login ulang."
        403 -> "Token tidak valid atau sudah kadaluarsa. Silakan login ulang."
        404 -> "Data tidak ditemukan"
        500 -> "Terjadi kesalahan pada server"
        else -> "Permintaan gagal (HTTP ${error.code()})"
    }
}
