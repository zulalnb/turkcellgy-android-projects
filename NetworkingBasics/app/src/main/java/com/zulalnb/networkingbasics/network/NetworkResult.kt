package com.zulalnb.networkingbasics.network

// OkHttp ve Retrofit sonuçlarını tek tip başarı/hata modelinde toplar.
sealed interface NetworkResult<out T> {
    data class Success<T>(val statusCode: Int, val data: T) : NetworkResult<T>
    data class Error(val message: String, val statusCode: Int? = null) : NetworkResult<Nothing>
}
