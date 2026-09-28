package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.elsony.nextplayerfix.FixConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NextPlayer Fix", appName)
    }

    @Test
    fun `test preferences save and read`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val config = FixConfig(
            backgroundPlayback = false,
            seekSeconds = 30
        )
        FixConfig.saveToPreferences(context, config)

        val prefs = context.getSharedPreferences(FixConfig.PREFS_NAME, Context.MODE_PRIVATE)
        val loaded = FixConfig.fromPreferences(prefs)
        assertEquals(false, loaded.backgroundPlayback)
        assertEquals(30, loaded.seekSeconds)
    }

    @Test
    fun `test bundle serialization in Robolectric`() {
        val original = FixConfig(
            backgroundPlayback = false,
            ignoreAudioFocus = true,
            unlockSpeed = true,
            maxSpeed = 5.0f,
            volumeBoost = false,
            volumeBoostPercent = 120,
            codecFallback = true,
            seekSeconds = 15,
            preventPauseHeadset = true,
            rememberPosition = false
        )
        val bundle = original.toBundle()
        val restored = FixConfig.fromBundle(bundle)

        assertEquals(original.backgroundPlayback, restored.backgroundPlayback)
        assertEquals(original.ignoreAudioFocus, restored.ignoreAudioFocus)
        assertEquals(original.unlockSpeed, restored.unlockSpeed)
        assertEquals(original.maxSpeed, restored.maxSpeed, 0.01f)
        assertEquals(original.volumeBoost, restored.volumeBoost)
        assertEquals(original.volumeBoostPercent, restored.volumeBoostPercent)
        assertEquals(original.codecFallback, restored.codecFallback)
        assertEquals(original.seekSeconds, restored.seekSeconds)
        assertEquals(original.preventPauseHeadset, restored.preventPauseHeadset)
        assertEquals(original.rememberPosition, restored.rememberPosition)
    }
}
