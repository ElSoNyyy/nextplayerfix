package com.elsony.nextplayerfix

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle

data class FixConfig(
    val backgroundPlayback: Boolean = true,
    val ignoreAudioFocus: Boolean = true,
    val unlockSpeed: Boolean = true,
    val maxSpeed: Float = 4.0f,
    val volumeBoost: Boolean = true,
    val volumeBoostPercent: Int = 150,
    val codecFallback: Boolean = true,
    val seekSeconds: Int = 10,
    val preventPauseHeadset: Boolean = false,
    val rememberPosition: Boolean = true
) {
    fun toBundle(): Bundle {
        return Bundle().apply {
            putBoolean(KEY_BACKGROUND_PLAYBACK, backgroundPlayback)
            putBoolean(KEY_IGNORE_AUDIO_FOCUS, ignoreAudioFocus)
            putBoolean(KEY_UNLOCK_SPEED, unlockSpeed)
            putFloat(KEY_MAX_SPEED, maxSpeed)
            putBoolean(KEY_VOLUME_BOOST, volumeBoost)
            putInt(KEY_VOLUME_BOOST_PERCENT, volumeBoostPercent)
            putBoolean(KEY_CODEC_FALLBACK, codecFallback)
            putInt(KEY_SEEK_SECONDS, seekSeconds)
            putBoolean(KEY_PREVENT_PAUSE_HEADSET, preventPauseHeadset)
            putBoolean(KEY_REMEMBER_POSITION, rememberPosition)
        }
    }

    companion object {
        const val PREFS_NAME = "nextplayer_fix_prefs"
        const val AUTHORITY = "com.aistudio.nextplayerfix.mnhzpt.provider"
        const val METHOD_GET_CONFIG = "getConfig"

        const val KEY_BACKGROUND_PLAYBACK = "background_playback"
        const val KEY_IGNORE_AUDIO_FOCUS = "ignore_audio_focus"
        const val KEY_UNLOCK_SPEED = "unlock_speed"
        const val KEY_MAX_SPEED = "max_speed"
        const val KEY_VOLUME_BOOST = "volume_boost"
        const val KEY_VOLUME_BOOST_PERCENT = "volume_boost_percent"
        const val KEY_CODEC_FALLBACK = "codec_fallback"
        const val KEY_SEEK_SECONDS = "seek_seconds"
        const val KEY_PREVENT_PAUSE_HEADSET = "prevent_pause_headset"
        const val KEY_REMEMBER_POSITION = "remember_position"

        fun fromPreferences(prefs: SharedPreferences): FixConfig {
            return FixConfig(
                backgroundPlayback = prefs.getBoolean(KEY_BACKGROUND_PLAYBACK, true),
                ignoreAudioFocus = prefs.getBoolean(KEY_IGNORE_AUDIO_FOCUS, true),
                unlockSpeed = prefs.getBoolean(KEY_UNLOCK_SPEED, true),
                maxSpeed = prefs.getFloat(KEY_MAX_SPEED, 4.0f),
                volumeBoost = prefs.getBoolean(KEY_VOLUME_BOOST, true),
                volumeBoostPercent = prefs.getInt(KEY_VOLUME_BOOST_PERCENT, 150),
                codecFallback = prefs.getBoolean(KEY_CODEC_FALLBACK, true),
                seekSeconds = prefs.getInt(KEY_SEEK_SECONDS, 10),
                preventPauseHeadset = prefs.getBoolean(KEY_PREVENT_PAUSE_HEADSET, false),
                rememberPosition = prefs.getBoolean(KEY_REMEMBER_POSITION, true)
            )
        }

        fun saveToPreferences(context: Context, config: FixConfig) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().apply {
                putBoolean(KEY_BACKGROUND_PLAYBACK, config.backgroundPlayback)
                putBoolean(KEY_IGNORE_AUDIO_FOCUS, config.ignoreAudioFocus)
                putBoolean(KEY_UNLOCK_SPEED, config.unlockSpeed)
                putFloat(KEY_MAX_SPEED, config.maxSpeed)
                putBoolean(KEY_VOLUME_BOOST, config.volumeBoost)
                putInt(KEY_VOLUME_BOOST_PERCENT, config.volumeBoostPercent)
                putBoolean(KEY_CODEC_FALLBACK, config.codecFallback)
                putInt(KEY_SEEK_SECONDS, config.seekSeconds)
                putBoolean(KEY_PREVENT_PAUSE_HEADSET, config.preventPauseHeadset)
                putBoolean(KEY_REMEMBER_POSITION, config.rememberPosition)
                apply()
            }
        }

        fun fromBundle(bundle: Bundle?): FixConfig {
            if (bundle == null) return FixConfig()
            return FixConfig(
                backgroundPlayback = bundle.getBoolean(KEY_BACKGROUND_PLAYBACK, true),
                ignoreAudioFocus = bundle.getBoolean(KEY_IGNORE_AUDIO_FOCUS, true),
                unlockSpeed = bundle.getBoolean(KEY_UNLOCK_SPEED, true),
                maxSpeed = bundle.getFloat(KEY_MAX_SPEED, 4.0f),
                volumeBoost = bundle.getBoolean(KEY_VOLUME_BOOST, true),
                volumeBoostPercent = bundle.getInt(KEY_VOLUME_BOOST_PERCENT, 150),
                codecFallback = bundle.getBoolean(KEY_CODEC_FALLBACK, true),
                seekSeconds = bundle.getInt(KEY_SEEK_SECONDS, 10),
                preventPauseHeadset = bundle.getBoolean(KEY_PREVENT_PAUSE_HEADSET, false),
                rememberPosition = bundle.getBoolean(KEY_REMEMBER_POSITION, true)
            )
        }
    }
}
