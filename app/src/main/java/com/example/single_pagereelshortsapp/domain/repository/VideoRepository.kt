package com.example.single_pagereelshortsapp.domain.repository

import androidx.paging.PagingData
import com.example.single_pagereelshortsapp.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    fun getVideos(): Flow<PagingData<Video>>
}