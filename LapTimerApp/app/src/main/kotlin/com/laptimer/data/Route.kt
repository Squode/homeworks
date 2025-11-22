package com.laptimer.data

data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val altitude: Double = 0.0,
    val accuracy: Float = 0f
)

data class Route(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val points: List<LocationPoint>,
    val distance: Double, // meters
    val duration: Long, // milliseconds
    val createdAt: Long = System.currentTimeMillis()
)
