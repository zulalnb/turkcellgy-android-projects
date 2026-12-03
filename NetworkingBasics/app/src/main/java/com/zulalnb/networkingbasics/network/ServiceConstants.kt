package com.zulalnb.networkingbasics.network

object ServiceConstants {
    const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    const val ARRAY_URL = "posts"
    const val OBJECT_URL = "posts/1"

    const val ARRAY_FULL_URL = BASE_URL + ARRAY_URL
    const val OBJECT_FULL_URL = BASE_URL + OBJECT_URL
    const val JSON_MEDIA_TYPE = "application/json; charset=utf-8"

    const val SAMPLE_USER_ID = 1
    const val SAMPLE_TITLE = "Networking Basics"
    const val SAMPLE_BODY = "CRUD operations example"
    const val SAMPLE_UPDATED_TITLE = "Networking Basics (Updated)"
    const val SAMPLE_UPDATED_BODY = "Updated CRUD operations example"
}
