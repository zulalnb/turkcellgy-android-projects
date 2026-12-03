package com.zulalnb.networkingbasics.model

import com.google.gson.annotations.SerializedName

// @SerializedName, R8 küçültmesinde JSON anahtar eşleşmesini korur.
data class Post(
    // POST isteklerinde id sunucu tarafından üretildiği için nullable.
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("userId")
    val userId: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("body")
    val body: String
)
