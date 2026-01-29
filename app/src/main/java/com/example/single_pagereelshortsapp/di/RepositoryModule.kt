package com.example.single_pagereelshortsapp.di

import com.example.single_pagereelshortsapp.data.repository.VideoRepositoryImpl
import com.example.single_pagereelshortsapp.domain.repository.VideoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindVideoRepository(
        impl: VideoRepositoryImpl
    ): VideoRepository
}
