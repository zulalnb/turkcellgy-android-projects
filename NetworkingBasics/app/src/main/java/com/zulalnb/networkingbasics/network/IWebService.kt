package com.zulalnb.networkingbasics.network

import com.zulalnb.networkingbasics.model.Post
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

// suspend ile Coroutines uyumlu, Response<T> ile HTTP durum koduna erişimli Retrofit arayüzü.
interface IWebService {

    @GET(ServiceConstants.OBJECT_URL)
    suspend fun getObject(): Response<Post>

    @GET(ServiceConstants.ARRAY_URL)
    suspend fun getArray(): Response<List<Post>>

    @POST(ServiceConstants.ARRAY_URL)
    suspend fun createPost(@Body post: Post): Response<Post>

    @PUT(ServiceConstants.OBJECT_URL)
    suspend fun updatePost(@Body post: Post): Response<Post>

    @DELETE(ServiceConstants.OBJECT_URL)
    suspend fun deletePost(): Response<Unit>
}
