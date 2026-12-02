package com.ighorosipov.core_testing.fake.player

import com.ighorosipov.domain.player.repository.PlayerRepository

class FakePlayerRepository : PlayerRepository {
    private var playing = false
    var playedUri: String? = null

    override suspend fun play(uri: String) {
        playedUri = uri
        playing = true
    }

    override suspend fun pause() {
        playing = false
    }

    override suspend fun stop() {
        playing = false
    }

    override fun isPlaying(): Boolean = playing
}