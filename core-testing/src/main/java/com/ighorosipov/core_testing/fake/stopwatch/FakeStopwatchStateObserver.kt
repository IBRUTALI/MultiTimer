package com.ighorosipov.core_testing.fake.stopwatch

import com.ighorosipov.domain.stopwatch.StopwatchStateObserver
import com.ighorosipov.domain.stopwatch.model.Stopwatch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeStopwatchStateObserver : StopwatchStateObserver {
    private val _states = MutableStateFlow<Map<String, Stopwatch>>(emptyMap())
    override fun states(): Flow<Map<String, Stopwatch>> = _states.asStateFlow()

    override fun snapshot(): List<Stopwatch> = _states.value.values.toList()

    override fun isRunning(id: String): Boolean = _states.value[id]?.isRunning == true

    fun emitState(state: Stopwatch?) {
        _states.value = if (state != null) mapOf(state.id to state) else emptyMap()
    }
}