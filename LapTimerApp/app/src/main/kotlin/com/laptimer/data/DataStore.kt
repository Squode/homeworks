package com.laptimer.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Simple in-memory data store for lap times and routes
 * In a production app, this would use Room database
 */
object DataStore {
    private val _lapSessions = MutableStateFlow<List<LapSession>>(emptyList())
    val lapSessions: StateFlow<List<LapSession>> = _lapSessions.asStateFlow()

    private val _routes = MutableStateFlow<List<Route>>(emptyList())
    val routes: StateFlow<List<Route>> = _routes.asStateFlow()

    fun saveLapSession(session: LapSession) {
        _lapSessions.value = _lapSessions.value + session
    }

    fun deleteLapSession(sessionId: String) {
        _lapSessions.value = _lapSessions.value.filter { it.id != sessionId }
    }

    fun saveRoute(route: Route) {
        _routes.value = _routes.value + route
    }

    fun deleteRoute(routeId: String) {
        _routes.value = _routes.value.filter { it.id != routeId }
    }

    fun clearAll() {
        _lapSessions.value = emptyList()
        _routes.value = emptyList()
    }
}
