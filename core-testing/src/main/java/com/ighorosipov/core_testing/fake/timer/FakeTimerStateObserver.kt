package com.ighorosipov.core_testing.fake.timer

import com.ighorosipov.domain.timer.TimerStateObserver
import com.ighorosipov.domain.timer.model.TimerRuntimeState
import com.ighorosipov.domain.timer.model.TimerStatus
import com.ighorosipov.domain.timer.model.isRunning
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeTimerStateObserver : TimerStateObserver {
    private val states = MutableStateFlow<Map<String, TimerRuntimeState>>(emptyMap())

    override fun states(): Flow<Map<String, TimerRuntimeState>> = states.asStateFlow()
    override fun stateFor(id: String): Flow<TimerRuntimeState?> {
        return flowOf()
    }

    override fun isRunning(id: String): Boolean {
        return states.value[id]?.status?.isRunning() == true
    }

    override fun snapshot(): List<TimerRuntimeState> {
        return emptyList()
    }

    fun setRunning(id: String, isRunning: Boolean) {
        val current = states.value.toMutableMap()
        current[id] = TimerRuntimeState(
            id = id,
            name = "Test",
            remainingMs = 60000L,
            durationMs = 60000L,
            ringtoneUri = null,
            colorHex = "#FFFFFF",
            status = if (isRunning) TimerStatus.RUNNING else TimerStatus.IDLE
        )
        states.value = current
    }
}