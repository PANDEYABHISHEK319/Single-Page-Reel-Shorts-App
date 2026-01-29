package com.example.single_pagereelshortsapp.domain.usecases

import androidx.paging.PagingData
import com.example.single_pagereelshortsapp.domain.model.Video
import com.example.single_pagereelshortsapp.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetVideosUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    operator fun invoke(): Flow<PagingData<Video>> =
        repository.getVideos()
}