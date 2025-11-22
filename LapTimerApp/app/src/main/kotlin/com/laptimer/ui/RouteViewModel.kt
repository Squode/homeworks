package com.laptimer.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laptimer.data.DataStore
import com.laptimer.data.LocationPoint
import com.laptimer.data.Route
import com.laptimer.utils.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RouteTrackingState(
    val isTracking: Boolean = false,
    val currentPoints: List<LocationPoint> = emptyList(),
    val currentDistance: Double = 0.0,
    val duration: Long = 0L,
    val routes: List<Route> = emptyList(),
    val hasLocationPermission: Boolean = false
)

class RouteViewModel(application: Application) : AndroidViewModel(application) {
    private val locationHelper = LocationHelper(application)

    private val _state = MutableStateFlow(RouteTrackingState())
    val state: StateFlow<RouteTrackingState> = _state.asStateFlow()

    private var trackingStartTime = 0L

    init {
        viewModelScope.launch {
            DataStore.routes.collect { routes ->
                _state.value = _state.value.copy(routes = routes)
            }
        }
        checkLocationPermission()
    }

    fun checkLocationPermission() {
        _state.value = _state.value.copy(
            hasLocationPermission = locationHelper.hasLocationPermission()
        )
    }

    fun startTracking() {
        if (!locationHelper.hasLocationPermission()) return

        trackingStartTime = System.currentTimeMillis()
        _state.value = _state.value.copy(
            isTracking = true,
            currentPoints = emptyList(),
            currentDistance = 0.0,
            duration = 0L
        )

        viewModelScope.launch {
            locationHelper.getLocationUpdates().collect { point ->
                val newPoints = _state.value.currentPoints + point
                val distance = locationHelper.calculateDistance(newPoints)
                val duration = System.currentTimeMillis() - trackingStartTime

                _state.value = _state.value.copy(
                    currentPoints = newPoints,
                    currentDistance = distance,
                    duration = duration
                )
            }
        }
    }

    fun stopTracking() {
        _state.value = _state.value.copy(isTracking = false)
    }

    fun saveRoute(name: String) {
        if (_state.value.currentPoints.isEmpty()) return

        val route = Route(
            name = name,
            points = _state.value.currentPoints,
            distance = _state.value.currentDistance,
            duration = _state.value.duration
        )
        DataStore.saveRoute(route)

        _state.value = _state.value.copy(
            currentPoints = emptyList(),
            currentDistance = 0.0,
            duration = 0L
        )
    }

    fun deleteRoute(routeId: String) {
        DataStore.deleteRoute(routeId)
    }

    fun resetTracking() {
        _state.value = _state.value.copy(
            isTracking = false,
            currentPoints = emptyList(),
            currentDistance = 0.0,
            duration = 0L
        )
    }
}
