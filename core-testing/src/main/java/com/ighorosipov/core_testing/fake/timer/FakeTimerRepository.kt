package com.ighorosipov.core_testing.fake.timer

import com.ighorosipov.domain.timer.model.Timer
import com.ighorosipov.domain.timer.repository.TimerRepository
import com.ighorosipov.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow


class FakeTimerRepository : TimerRepository {
    private val timers = MutableStateFlow<List<Timer>>(emptyList())

    override suspend fun insertTimer(timer: Timer): Resource<Unit> {
        timers.value += timer
        return Resource.Success(Unit)
    }

    override suspend fun getTimerById(timerId: String): Resource<Timer> {
        val timer = timers.value.find { it.id == timerId }
        return if (timer != null) Resource.Success(timer)
        else Resource.Error("Not found", null)
    }

    override suspend fun getTimers(): Resource<List<Timer>> {
        return Resource.Success(timers.value)
    }

    override fun observeTimers(): Flow<List<Timer>> = timers.asStateFlow()

    override suspend fun deleteTimer(timerId: String): Resource<Unit> {
        timers.value = timers.value.filterNot { it.id == timerId }
        return Resource.Success(Unit)
    }
}