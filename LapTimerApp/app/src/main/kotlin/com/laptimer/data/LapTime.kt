package com.laptimer.data

data class LapTime(
    val id: String = java.util.UUID.randomUUID().toString(),
    val lapNumber: Int,
    val time: Long, // milliseconds
    val timestamp: Long = System.currentTimeMillis(),
    val sessionId: String
)

data class LapSession(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val totalTime: Long,
    val laps: List<LapTime>,
    val createdAt: Long = System.currentTimeMillis()
)
