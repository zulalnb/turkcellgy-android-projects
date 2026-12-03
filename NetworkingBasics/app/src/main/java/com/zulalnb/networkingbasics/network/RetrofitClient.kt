package com.zulalnb.networkingbasics.network

import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Retrofit ve servis örneğini by lazy ile tek seferde üreten sağlayıcı.
object RetrofitClient {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(ServiceConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val service: IWebService by lazy {
        retrofit.create(IWebService::class.java)
    }

    // Retrofit yanıtlarını ve ağ hatalarını merkezi olarak NetworkResult'a çevirir.
    suspend fun <T> safeApiCall(call: suspend () -> Response<T>): NetworkResult<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(statusCode = response.code(), data = body)
                } else {
                    NetworkResult.Error(
                        message = "Sunucudan boş yanıt döndü.",
                        statusCode = response.code()
                    )
                }
            } else {
                val errorText = response.errorBody()?.string()
                    ?.takeIf { it.isNotBlank() }
                    ?: response.message().ifBlank { "HTTP ${response.code()}" }
                NetworkResult.Error(
                    message = errorText,
                    statusCode = response.code()
                )
            }
        } catch (e: CancellationException) {
            // Coroutine iptalini yutmamak için yeniden fırlatılır.
            throw e
        } catch (e: Exception) {
            NetworkResult.Error(message = e.localizedMessage ?: "Bilinmeyen ağ hatası")
        }
    }
}
