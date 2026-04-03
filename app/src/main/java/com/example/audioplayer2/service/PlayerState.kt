package com.example.audioplayer2.service

import com.example.audioplayer2.model.AudioTrack

data class PlayerState(
    val currentTrack: AudioTrack? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0,
    val duration: Long = 0,
    val volume: Float = 1f,
    val isShuffleEnabled: Boolean = false,
    @androidx.media3.common.Player.RepeatMode val repeatMode: Int = androidx.media3.common.Player.REPEAT_MODE_OFF
)
