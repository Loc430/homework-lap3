package com.example.imagegallery

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface UnsplashApiService {
    @GET("search/photos")
    suspend fun getImages(
        @Header("Authorization") auth: String,
        @Query("query") query: String = "nature",
        @Query("page") page: Int,
        @Query("per_page") perPage: Int
    ): UnsplashResponse
}