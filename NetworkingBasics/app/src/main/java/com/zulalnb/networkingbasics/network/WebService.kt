package com.zulalnb.networkingbasics.network

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.zulalnb.networkingbasics.model.Post
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

// Eski AsyncTask yerine Coroutines ile çalışan OkHttp servisi.
class WebService(
    private val client: OkHttpClient = defaultClient,
    private val gson: Gson = Gson()
) {

    suspend fun getObject(): NetworkResult<Post> {
        val request = Request.Builder()
            .url(ServiceConstants.OBJECT_FULL_URL)
            .get()
            .build()

        return executeRequest(request) { body ->
            gson.fromJson(body, Post::class.java)
        }
    }

    suspend fun getArray(): NetworkResult<List<Post>> {
        val request = Request.Builder()
            .url(ServiceConstants.ARRAY_FULL_URL)
            .get()
            .build()

        // TypeToken, generic liste tipini çalışma zamanında Gson'a bildirir.
        val listType = object : TypeToken<List<Post>>() {}.type
        return executeRequest(request) { body ->
            gson.fromJson(body, listType)
        }
    }

    suspend fun createPost(post: Post): NetworkResult<Post> {
        val requestBody = gson.toJson(post)
            .toRequestBody(ServiceConstants.JSON_MEDIA_TYPE.toMediaType())

        val request = Request.Builder()
            .url(ServiceConstants.ARRAY_FULL_URL)
            .post(requestBody)
            .build()

        return executeRequest(request) { body ->
            gson.fromJson(body, Post::class.java)
        }
    }

    suspend fun updatePost(post: Post): NetworkResult<Post> {
        val requestBody = gson.toJson(post)
            .toRequestBody(ServiceConstants.JSON_MEDIA_TYPE.toMediaType())

        val request = Request.Builder()
            .url(ServiceConstants.OBJECT_FULL_URL)
            .put(requestBody)
            .build()

        return executeRequest(request) { body ->
            gson.fromJson(body, Post::class.java)
        }
    }

    suspend fun deletePost(): NetworkResult<String> {
        val request = Request.Builder()
            .url(ServiceConstants.OBJECT_FULL_URL)
            .delete()
            .build()

        return executeRequest(request) { body -> body }
    }

    // Ağ çağrısını arka plan I/O thread'inde çalıştırır.
    private suspend fun <T> executeRequest(
        request: Request,
        parser: (String) -> T
    ): NetworkResult<T> = withContext(Dispatchers.IO) {
        try {
            // use bloğu yanıt gövdesini otomatik kapatarak bağlantı sızıntısını önler.
            client.newCall(request).execute().use { response ->
                val rawBody = response.body.string()
                if (response.isSuccessful) {
                    NetworkResult.Success(
                        statusCode = response.code,
                        data = parser(rawBody)
                    )
                } else {
                    NetworkResult.Error(
                        message = rawBody.ifBlank { response.message.ifBlank { "HTTP ${response.code}" } },
                        statusCode = response.code
                    )
                }
            }
        } catch (e: CancellationException) {
            // Coroutine iptal mekanizmasını bozmamak için iptal istisnası yeniden fırlatılır.
            throw e
        } catch (e: Exception) {
            NetworkResult.Error(message = e.localizedMessage ?: "Bilinmeyen ağ hatası")
        }
    }

    companion object {
        // Bağlantı havuzunu paylaşmak için tekil OkHttpClient kullanılır.
        private val defaultClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()
        }
    }
}
