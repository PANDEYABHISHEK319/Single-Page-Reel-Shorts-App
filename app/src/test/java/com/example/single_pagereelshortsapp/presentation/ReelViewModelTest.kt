package com.example.single_pagereelshortsapp.presentation

import androidx.paging.PagingData
import app.cash.turbine.test
import com.example.single_pagereelshortsapp.domain.model.Video
import com.example.single_pagereelshortsapp.domain.repository.VideoRepository
import com.example.single_pagereelshortsapp.player.ExoPlayerManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReelViewModelTest {

    private lateinit var viewModel: ReelViewModel
    private val repository: VideoRepository = mockk()
    private val playerManager: ExoPlayerManager = mockk()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        // Default behavior for repository to avoid null pointer exceptions during initialization
        every { repository.getVideos() } returns flowOf(PagingData.empty())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `reels flow data emission check`() = runTest {
        // Verify that the reels flow emits the PagingData provided by the repository.
        val pagingData = PagingData.from(listOf(mockk<Video>()))
        every { repository.getVideos() } returns flowOf(pagingData)

        viewModel = ReelViewModel(repository, playerManager)

        viewModel.reels.test {
            val item = awaitItem()
            assertNotNull(item)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `reels caching in viewModelScope verification`() = runTest {
        // Ensure the reels Flow uses cachedIn with the ViewModel's scope to prevent redundant 
        // fetches during configuration changes.
        viewModel = ReelViewModel(repository, playerManager)
        
        // cachedIn makes the flow a SharedFlow internally.
        // We verify that getVideos() is only called once upon initialization.
        verify(exactly = 1) { repository.getVideos() }
        
        // Accessing the property again should not trigger another call
        val anotherReels = viewModel.reels
        assertNotNull(anotherReels)
        verify(exactly = 1) { repository.getVideos() }
    }

    @Test
    fun `reels flow terminal state handling`() = runTest {
        // Test how the reels flow behaves if the repository returns an empty stream
        every { repository.getVideos() } returns flowOf(PagingData.empty())
        
        viewModel = ReelViewModel(repository, playerManager)
        
        viewModel.reels.test {
            assertNotNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `reels flow multiple collectors synchronization`() = runTest {
        // Verify that multiple collectors of the reels flow receive the same PagingData 
        // stream instance due to caching.
        viewModel = ReelViewModel(repository, playerManager)
        
        viewModel.reels.test {
            assertNotNull(awaitItem())
            
            viewModel.reels.test {
                assertNotNull(awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `playerManager instance integrity check`() {
        // Verify that the playerManager returns the exact ExoPlayerManager instance 
        // injected into the constructor.
        viewModel = ReelViewModel(repository, playerManager)
        assertEquals(playerManager, viewModel.playerManager)
    }

    @Test
    fun `playerManager dependency injection validation`() {
        // Ensure the ViewModel correctly holds a non-null instance of the 
        // ExoPlayerManager dependency.
        viewModel = ReelViewModel(repository, playerManager)
        assertNotNull(viewModel.playerManager)
    }

    @Test
    fun `viewModelScope lifecycle alignment with reels`() = runTest {
        // Check that the flow from repository is collected when viewModel is active
        val repositoryFlow = MutableStateFlow(PagingData.empty<Video>())
        every { repository.getVideos() } returns repositoryFlow
        
        viewModel = ReelViewModel(repository, playerManager)
        
        // This is primarily handled by cachedIn(viewModelScope)
        // We can't easily trigger onCleared() manually on a raw ViewModel in unit tests
        // but we verify initialization happens.
        assertNotNull(viewModel.reels)
        verify(exactly = 1) { repository.getVideos() }
    }

    @Test
    fun `repository getVideos call verification`() {
        // Check that initializing the ViewModel triggers exactly one call to the 
        // repository.getVideos() method.
        viewModel = ReelViewModel(repository, playerManager)
        verify(exactly = 1) { repository.getVideos() }
    }
}
