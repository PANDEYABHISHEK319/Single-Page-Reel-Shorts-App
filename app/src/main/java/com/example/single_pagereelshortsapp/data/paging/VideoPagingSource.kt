package com.example.single_pagereelshortsapp.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.single_pagereelshortsapp.data.api.VideoApi
import com.example.single_pagereelshortsapp.data.model.VideoDto


class VideoPagingSource(
    private val api: VideoApi
) : PagingSource<Int, VideoDto>() { // Change String to VideoDto

    override fun getRefreshKey(state: PagingState<Int, VideoDto>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: PagingSource.LoadParams<Int>): LoadResult<Int, VideoDto> {
        return try {
            val page = params.key ?: 1
            val response = api.getVideos(page)

            LoadResult.Page(
                data = response.videos, // Pass the List<VideoDto> directly
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.videos.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}

