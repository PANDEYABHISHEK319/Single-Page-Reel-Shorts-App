package com.example.single_pagereelshortsapp.player

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ExoPlayerManagerTest {

    private lateinit var player: ExoPlayer
    private lateinit var exoPlayerManager: ExoPlayerManager

    @Before
    fun setup() {
        // Mock the ExoPlayer with relaxed=true to ignore unimportant calls
        player = mockk(relaxed = true)
        exoPlayerManager = ExoPlayerManager(player)
        
        // Mocking MediaItem as it depends on Android's Uri class which isn't available in pure JUnit tests
        mockkStatic(MediaItem::class)
    }

    @After
    fun tearDown() {
        unmockkStatic(MediaItem::class)
    }

    @Test
    fun `play method initial call logic`() {
        val url = "https://example.com/video.mp4"
        val mediaItem = mockk<MediaItem>()
        every { MediaItem.fromUri(url) } returns mediaItem

        exoPlayerManager.play(url)

        // Verify that calling play for the first time sets the media item, prepares the player, and sets playWhenReady to true.
        verify(exactly = 1) {
            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true
        }
    }

    @Test
    fun `play method idempotent URL check`() {
        val url = "https://example.com/video.mp4"
        val mediaItem = mockk<MediaItem>()
        every { MediaItem.fromUri(url) } returns mediaItem

        // Call play twice with the same URL
        exoPlayerManager.play(url)
        exoPlayerManager.play(url)

        // Verify that the player methods are only called once despite multiple play() calls with same URL
        verify(exactly = 1) {
            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true
        }
    }

    @Test
    fun `play method URL change logic`() {
        val url1 = "https://example.com/video1.mp4"
        val url2 = "https://example.com/video2.mp4"
        val mediaItem1 = mockk<MediaItem>()
        val mediaItem2 = mockk<MediaItem>()
        every { MediaItem.fromUri(url1) } returns mediaItem1
        every { MediaItem.fromUri(url2) } returns mediaItem2

        exoPlayerManager.play(url1)
        exoPlayerManager.play(url2)

        // Verify that calling play with a different URL updates currentUrl and re-initializes the player.
        verify(exactly = 1) { player.setMediaItem(mediaItem1) }
        verify(exactly = 1) { player.setMediaItem(mediaItem2) }
        verify(exactly = 2) { player.prepare() }
    }

    @Test
    fun `play method empty URL handling`() {
        val url = ""
        val mediaItem = mockk<MediaItem>()
        every { MediaItem.fromUri(url) } returns mediaItem

        exoPlayerManager.play(url)

        // Verify that even an empty URL (if allowed by fromUri) triggers the player initialization
        verify {
            player.setMediaItem(mediaItem)
            player.prepare()
        }
    }

    @Test
    fun `play method null URL safety`() {
        // Since the parameter is non-nullable String, we test a malformed/junk string.
        val url = "malformed_url"
        val mediaItem = mockk<MediaItem>()
        every { MediaItem.fromUri(url) } returns mediaItem

        exoPlayerManager.play(url)

        verify { player.setMediaItem(mediaItem) }
    }

    @Test
    fun `getPlayer instance integrity`() {
        // Verify that getPlayer returns the exact same ExoPlayer instance provided during construction.
        assertEquals(player, exoPlayerManager.getPlayer())
    }

    @Test
    fun `preload method queue logic`() {
        val url = "https://example.com/video.mp4"
        val mediaItem = mockk<MediaItem>()
        every { MediaItem.fromUri(url) } returns mediaItem

        exoPlayerManager.preload(url)

        // Verify that preload adds a MediaItem and calls prepare
        verify(exactly = 1) {
            player.addMediaItem(mediaItem)
            player.prepare()
        }
    }

    @Test
    fun `preload method vs play sequence`() {
        val url = "https://example.com/video.mp4"
        val mediaItem = mockk<MediaItem>()
        every { MediaItem.fromUri(url) } returns mediaItem

        exoPlayerManager.preload(url)
        exoPlayerManager.play(url)

        // In current implementation, play() will call setMediaItem even if it was previously preloaded via addMediaItem
        verify {
            player.addMediaItem(mediaItem)
            player.setMediaItem(mediaItem)
        }
    }

    @Test
    fun `preload method multiple calls`() {
        val url1 = "url1"
        val url2 = "url2"
        val mediaItem1 = mockk<MediaItem>()
        val mediaItem2 = mockk<MediaItem>()
        every { MediaItem.fromUri(url1) } returns mediaItem1
        every { MediaItem.fromUri(url2) } returns mediaItem2

        exoPlayerManager.preload(url1)
        exoPlayerManager.preload(url2)

        // Verify multiple preloads correctly append items
        verify(exactly = 1) { player.addMediaItem(mediaItem1) }
        verify(exactly = 1) { player.addMediaItem(mediaItem2) }
    }

    @Test
    fun `play method after release state`() {
        exoPlayerManager.release()
        verify { player.release() }
        
        val url = "url"
        val mediaItem = mockk<MediaItem>()
        every { MediaItem.fromUri(url) } returns mediaItem
        
        // play() doesn't currently check for release state, so it should still try to call player methods
        exoPlayerManager.play(url)
        verify { player.setMediaItem(mediaItem) }
    }

    @Test
    fun `preload method empty string URI`() {
        val url = ""
        val mediaItem = mockk<MediaItem>()
        every { MediaItem.fromUri(url) } returns mediaItem

        exoPlayerManager.preload(url)
        verify { player.addMediaItem(mediaItem) }
    }

    @Test
    fun `play method concurrency race condition`() {
        val url1 = "url1"
        val url2 = "url2"
        val mediaItem1 = mockk<MediaItem>()
        val mediaItem2 = mockk<MediaItem>()
        every { MediaItem.fromUri(url1) } returns mediaItem1
        every { MediaItem.fromUri(url2) } returns mediaItem2
        
        // Simulating rapid successive calls
        exoPlayerManager.play(url1)
        exoPlayerManager.play(url2)
        exoPlayerManager.play(url1)
        
        verify(exactly = 2) { player.setMediaItem(mediaItem1) }
        verify(exactly = 1) { player.setMediaItem(mediaItem2) }
    }
}
