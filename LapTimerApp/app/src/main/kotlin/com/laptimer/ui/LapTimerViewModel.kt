package com.laptimer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laptimer.data.DataStore
import com.laptimer.data.LapSession
import com.laptimer.data.LapTime
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LapTimerState(
    val isRunning: Boolean = false,
    val currentTime: Long = 0L,
    val currentLaps: List<LapTime> = emptyList(),
    val sessions: List<LapSession> = emptyList()
)

class LapTimerViewModel : ViewModel() {
    private val _state = MutableStateFlow(LapTimerState())
    val state: StateFlow<LapTimerState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var startTime = 0L
    private var elapsedTime = 0L
    private val currentSessionId = java.util.UUID.randomUUID().toString()

    init {
        viewModelScope.launch {
            DataStore.lapSessions.collect { sessions ->
                _state.value = _state.value.copy(sessions = sessions)
            }
        }
    }

    fun startTimer() {
        if (_state.value.isRunning) return

        startTime = System.currentTimeMillis() - elapsedTime
        _state.value = _state.value.copy(isRunning = true)

        timerJob = viewModelScope.launch {
            while (true) {
                delay(10L)
                elapsedTime = System.currentTimeMillis() - startTime
                _state.value = _state.value.copy(currentTime = elapsedTime)
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _state.value = _state.value.copy(isRunning = false)
    }

    fun recordLap() {
        val lapNumber = _state.value.currentLaps.size + 1
        val lapTime = LapTime(
            lapNumber = lapNumber,
            time = _state.value.currentTime,
            sessionId = currentSessionId
        )
        _state.value = _state.value.copy(
            currentLaps = _state.value.currentLaps + lapTime
        )
    }

    fun resetTimer() {
        stopTimer()
        elapsedTime = 0L
        _state.value = _state.value.copy(
            currentTime = 0L,
            currentLaps = emptyList()
        )
    }

    fun saveSession(name: String) {
        if (_state.value.currentLaps.isEmpty()) return

        val session = LapSession(
            name = name,
            totalTime = _state.value.currentTime,
            laps = _state.value.currentLaps
        )
        DataStore.saveLapSession(session)
        resetTimer()
    }

    fun deleteSession(sessionId: String) {
        DataStore.deleteLapSession(sessionId)
    }
}
