package com.example.single_pagereelshortsapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.single_pagereelshortsapp.domain.repository.VideoRepository
import com.example.single_pagereelshortsapp.player.ExoPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ReelViewModel @Inject constructor(
    repository: VideoRepository,
    val playerManager: ExoPlayerManager
) : ViewModel() {

    val reels = repository.getVideos().cachedIn(viewModelScope)
}