package com.example.single_pagereelshortsapp.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

@UnstableApi
object VideoCache {

    private var cache: SimpleCache? = null

    @OptIn(UnstableApi::class)
    fun get(context: Context): Cache {
        return cache ?: SimpleCache(
            File(context.cacheDir, "video_cache"),
            LeastRecentlyUsedCacheEvictor(500 * 1024 * 1024)
        ).also { cache = it }
    }
}