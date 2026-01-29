package com.example.single_pagereelshortsapp.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import com.example.single_pagereelshortsapp.player.ExoPlayerManager


@Composable
fun ReelPlayer(
    url: String,
    playerManager: ExoPlayerManager
) {
    val context = LocalContext.current

    DisposableEffect(url) {
        playerManager.play(url)
        onDispose { }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            PlayerView(context).apply {
                player = playerManager.getPlayer()
                useController = false
            }
        }
    )
}
