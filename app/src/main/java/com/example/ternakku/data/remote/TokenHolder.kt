package com.example.ternakku.data.remote

/** Menyimpan JWT aktif di memori agar bisa dipakai oleh OkHttp interceptor. */
object TokenHolder {

    @Volatile
    var token: String? = null

    fun set(value: String?) {
        token = value
    }

    fun clear() {
        token = null
    }
}
