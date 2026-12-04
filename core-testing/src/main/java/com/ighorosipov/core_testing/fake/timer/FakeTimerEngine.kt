package com.ighorosipov.core_testing.fake.timer

import com.ighorosipov.domain.timer.model.TimerRuntimeState
import com.ighorosipov.domain.timer.model.isRunning
import com.ighorosipov.domain.timer.repository.TimerEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeTimerEngine : TimerEngine {
    private val _states = MutableStateFlow<Map<String, TimerRuntimeState>>(emptyMap())
    override val states = _states.asStateFlow()

    fun setStates(newMap: Map<String, TimerRuntimeState>) {
        _states.value = newMap
    }

    override fun snapshot(): List<TimerRuntimeState> = _states.value.values.toList()
    override fun hasRunning(): Boolean = _states.value.values.any { it.status.isRunning() }

    override fun start(id: String, durationMs: Long, name: String, ringtoneUri: String?, colorHex: String) {}
    override fun pause(id: String) {}
    override fun stop(id: String, durationMs: Long) {}
    override fun stopAll() {}
    override fun restore(states: List<TimerRuntimeState>) {}
    override fun tick(deltaMs: Long): List<TimerRuntimeState> = emptyList()
}