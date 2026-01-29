package com.example.single_pagereelshortsapp.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.paging.compose.collectAsLazyPagingItems

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelScreen(
    viewModel: ReelViewModel = hiltViewModel()
) {


    val reels = viewModel.reels.collectAsLazyPagingItems()
    val pagerState = rememberPagerState(pageCount = {reels.itemCount})
    val context = LocalContext.current

    val playerView = remember {
        PlayerView(context).apply {
            player = viewModel.playerManager.getPlayer()
            useController = false
            setKeepContentOnPlayerReset(true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {

        // Player
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { playerView }
        )

        // Pager
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            LaunchedEffect(page) {
                reels[page]?.let { video ->
                    viewModel.playerManager.play(video.url)
                }
            }
        }
    }



   /* when (reels.loadState.refresh) {
        is LoadState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is LoadState.Error -> {
            Text(
                "Failed to load reels",
                modifier = Modifier.fillMaxSize(),
                textAlign = TextAlign.Center,
                color = Color.Red
            )
        }

        else -> {
            val pagerState = rememberPagerState(
                initialPage = 0,
                pageCount = { reels.itemCount }
            )

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->

                val isActive = page == pagerState.currentPage
                LaunchedEffect(isActive) {
                    if (!isActive) {
                        viewModel.playerManager.getPlayer().pause()
                    }
                }
                reels[page]?.let { video ->
                    ReelPlayer(
                        url = video.url,
                        playerManager = viewModel.playerManager
                    )
                }
            }
        }
    }*/


    /*val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { reels.itemCount }
    )

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
    ) { page ->

        LaunchedEffect(pagerState.currentPage) {
            reels[pagerState.currentPage]?.let {
                viewModel.playerManager.play(it.url)
            }
        }

        reels[page]?.let { video ->
            ReelPlayer(
                url = video.url,
                playerManager = viewModel.playerManager
            )
        }
    }*/
}
