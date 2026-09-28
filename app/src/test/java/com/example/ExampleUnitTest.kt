package com.example

import com.elsony.nextplayerfix.FixConfig
import com.elsony.nextplayerfix.ModuleStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testModuleStatusDefault() {
        // Without Xposed framework hook, default status is false
        assertFalse(ModuleStatus.isModuleActive())
    }

    @Test
    fun testFixConfigDefaults() {
        val config = FixConfig()
        assertTrue(config.backgroundPlayback)
        assertTrue(config.ignoreAudioFocus)
        assertTrue(config.unlockSpeed)
        assertEquals(4.0f, config.maxSpeed, 0.01f)
        assertTrue(config.volumeBoost)
        assertEquals(150, config.volumeBoostPercent)
        assertTrue(config.codecFallback)
        assertEquals(10, config.seekSeconds)
    }

    @Test
    fun testFixConfigCustomValues() {
        val custom = FixConfig(
            backgroundPlayback = false,
            ignoreAudioFocus = false,
            unlockSpeed = false,
            maxSpeed = 2.5f,
            volumeBoost = false,
            volumeBoostPercent = 100,
            codecFallback = false,
            seekSeconds = 30,
            preventPauseHeadset = true,
            rememberPosition = false
        )
        assertFalse(custom.backgroundPlayback)
        assertFalse(custom.ignoreAudioFocus)
        assertFalse(custom.unlockSpeed)
        assertEquals(2.5f, custom.maxSpeed, 0.01f)
        assertFalse(custom.volumeBoost)
        assertEquals(100, custom.volumeBoostPercent)
        assertFalse(custom.codecFallback)
        assertEquals(30, custom.seekSeconds)
        assertTrue(custom.preventPauseHeadset)
        assertFalse(custom.rememberPosition)
    }
}
