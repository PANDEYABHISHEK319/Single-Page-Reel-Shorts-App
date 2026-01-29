package com.example.single_pagereelshortsapp.domain.model

data class Video(
    val id: String,
    val url: String,
    val durationSec: Int? = null,
    val thumbnailUrl: String? = null
)