package com.laptimer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.laptimer.data.LapSession
import com.laptimer.utils.TimeFormatter
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LapTimeScreen(viewModel: LapTimerViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Timer Display
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = TimeFormatter.formatTime(state.currentTime),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Start/Stop Button
                    Button(
                        onClick = {
                            if (state.isRunning) {
                                viewModel.stopTimer()
                            } else {
                                viewModel.startTimer()
                            }
                        },
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(40.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (state.isRunning) "정지" else "시작"
                        )
                    }

                    // Lap Button
                    Button(
                        onClick = { viewModel.recordLap() },
                        enabled = state.isRunning,
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(40.dp)
                    ) {
                        Text("랩", fontSize = 18.sp)
                    }

                    // Reset Button
                    OutlinedButton(
                        onClick = { viewModel.resetTimer() },
                        enabled = !state.isRunning && state.currentTime > 0,
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(40.dp)
                    ) {
                        Text("리셋", fontSize = 16.sp)
                    }
                }

                if (state.currentLaps.isNotEmpty() && !state.isRunning) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("저장")
                    }
                }
            }
        }

        // Current Laps
        if (state.currentLaps.isNotEmpty()) {
            Text(
                "현재 랩",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.3f)
            ) {
                LazyColumn(
                    modifier = Modifier.padding(8.dp)
                ) {
                    items(state.currentLaps.reversed()) { lap ->
                        LapItem(lap)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Saved Sessions
        Text(
            "저장된 세션",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (state.sessions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "저장된 랩타임이 없습니다",
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(state.sessions.sortedByDescending { it.createdAt }) { session ->
                    SessionItem(
                        session = session,
                        onDelete = { viewModel.deleteSession(session.id) }
                    )
                }
            }
        }
    }

    if (showSaveDialog) {
        SaveSessionDialog(
            onDismiss = { showSaveDialog = false },
            onSave = { name ->
                viewModel.saveSession(name)
                showSaveDialog = false
            }
        )
    }
}

@Composable
fun LapItem(lap: com.laptimer.data.LapTime) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "랩 ${lap.lapNumber}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            TimeFormatter.formatTime(lap.time),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SessionItem(
    session: LapSession,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        session.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(Date(session.createdAt)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "삭제")
                }
            }

            Text(
                "총 시간: ${TimeFormatter.formatTime(session.totalTime)}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                "랩 수: ${session.laps.size}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (expanded) {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                session.laps.forEach { lap ->
                    LapItem(lap)
                }
            }
        }
    }
}

@Composable
fun SaveSessionDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var sessionName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("세션 저장") },
        text = {
            OutlinedTextField(
                value = sessionName,
                onValueChange = { sessionName = it },
                label = { Text("세션 이름") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (sessionName.isNotBlank()) {
                        onSave(sessionName)
                    }
                }
            ) {
                Text("저장")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}
