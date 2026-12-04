package com.ighorosipov.core_testing.fake.stopwatch

import com.ighorosipov.domain.stopwatch.StopwatchController

class FakeStopwatchController : StopwatchController {
    val startedIds = mutableListOf<String>()
    val pausedIds = mutableListOf<String>()
    val resumedIds = mutableListOf<String>()
    val stoppedIds = mutableListOf<String>()
    val lappedIds = mutableListOf<String>()
    var stopAllCalled = false

    override fun start(id: String, name: String, colorHex: String) { startedIds.add(id) }
    override fun pause(id: String) { pausedIds.add(id) }
    override fun resume(id: String) { resumedIds.add(id) }
    override fun stop(id: String) { stoppedIds.add(id) }
    override fun addLap(id: String) { lappedIds.add(id) }
    override fun stopAll() { stopAllCalled = true }
}
