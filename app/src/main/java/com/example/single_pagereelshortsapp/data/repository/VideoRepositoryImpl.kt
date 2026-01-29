package com.example.single_pagereelshortsapp.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.single_pagereelshortsapp.data.api.VideoApi
import com.example.single_pagereelshortsapp.data.paging.VideoPagingSource
import com.example.single_pagereelshortsapp.domain.model.Video
import com.example.single_pagereelshortsapp.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class VideoRepositoryImpl @Inject constructor(
    private val api: VideoApi
) : VideoRepository {

    override fun getVideos(): Flow<PagingData<Video>> =
        Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                VideoPagingSource(api)
            }
        ).flow.map { pagingData ->
            pagingData.map { dto ->
                Video(
                    id = dto.id.toString(),
                    url = dto.video_files.firstOrNull { it.link.endsWith(".mp4") }?.link ?: "",
                    thumbnailUrl = dto.image
                )
            }
        }
}
