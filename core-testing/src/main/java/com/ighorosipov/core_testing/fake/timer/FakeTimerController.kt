package com.ighorosipov.core_testing.fake.timer

import com.ighorosipov.domain.timer.TimerController
import com.ighorosipov.domain.timer.use_case.PauseTimerUseCase
import com.ighorosipov.domain.timer.use_case.StartTimerUseCase
import com.ighorosipov.domain.timer.use_case.StopTimerUseCase

class FakeTimerController : TimerController {
    val startedTimers = mutableListOf<String>()
    val pausedTimers = mutableListOf<String>()
    val stoppedTimers = mutableListOf<String>()

    override fun start(id: String, durationMs: Long, name: String, ringtoneUri: String?, colorHex: String) {
        startedTimers.add(id)
    }

    override fun pause(id: String) {
        pausedTimers.add(id)
    }

    override fun stop(id: String, durationMs: Long) {
        stoppedTimers.add(id)
    }

    override fun stopAll() {}
}

val fakeController = FakeTimerController()
val fakeStartTimerUseCase = StartTimerUseCase(fakeController)
val fakePauseTimerUseCase = PauseTimerUseCase(fakeController)
val fakeStopTimerUseCase = StopTimerUseCase(fakeController)