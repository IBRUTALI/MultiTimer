package com.ighorosipov.core_testing.fake.stopwatch

import com.ighorosipov.domain.stopwatch.model.Stopwatch
import com.ighorosipov.domain.stopwatch.repository.StopwatchEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeStopwatchEngine : StopwatchEngine {
    var statesMap: Map<String, Stopwatch> = emptyMap()

    override val states = MutableStateFlow(statesMap).asStateFlow()

    override fun snapshot(): List<Stopwatch> = statesMap.values.toList()
    override fun hasRunning(): Boolean = statesMap.values.any { it.isRunning }

    fun updateState(newMap: Map<String, Stopwatch>) {
        statesMap = newMap
        (states as MutableStateFlow).value = newMap
    }

    override fun start(id: String, name: String, colorHex: String) {}
    override fun pause(id: String) {}
    override fun resume(id: String) {}
    override fun stop(id: String) {}
    override fun addLap(id: String) {}
    override fun stopAll() {}
    override fun restore(states: List<Stopwatch>) {}
    override fun tick(deltaMs: Long) {}
}