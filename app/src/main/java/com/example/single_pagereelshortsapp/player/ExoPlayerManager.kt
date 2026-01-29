package com.example.single_pagereelshortsapp.player

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExoPlayerManager @Inject constructor(
    private val player: ExoPlayer
) {
    private  var currentUrl : String?= null
    fun play(url: String) {
        if (currentUrl == url) return
        currentUrl = url
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.playWhenReady = true
    }

    fun getPlayer(): ExoPlayer = player

    fun release() = player.release()
    fun preload(url: String) {
        val mediaItem = MediaItem.fromUri(url)
        player.addMediaItem(mediaItem)
        player.prepare()
    }
}
