package com.example.single_pagereelshortsapp.data.api

import com.example.single_pagereelshortsapp.data.model.VideoResponse
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface VideoApi {

    @GET("videos/popular")
    suspend fun getVideos(
        @Query("page") page: Int
    ): VideoResponse
}