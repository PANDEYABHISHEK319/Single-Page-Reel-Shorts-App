package com.example.single_pagereelshortsapp.data.model

data class VideoDto(
    val id: Int,
    val video_files: List<VideoFileDto>,
    val duration: Int? = null,
    val image: String? = null
)



