package com.laptimer.ui

import android.Manifest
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.laptimer.data.Route
import com.laptimer.utils.TimeFormatter
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RouteScreen(viewModel: RouteViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }

    val locationPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    LaunchedEffect(locationPermissions.allPermissionsGranted) {
        viewModel.checkLocationPermission()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Tracking Display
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
                // Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "거리",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            TimeFormatter.formatDistance(state.currentDistance),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "시간",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            TimeFormatter.formatTime(state.duration),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "포인트: ${state.currentPoints.size}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Control Buttons
                if (!state.hasLocationPermission) {
                    Button(
                        onClick = { locationPermissions.launchMultiplePermissionRequest() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("위치 권한 허용")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Start/Stop Button
                        Button(
                            onClick = {
                                if (state.isTracking) {
                                    viewModel.stopTracking()
                                } else {
                                    viewModel.startTracking()
                                }
                            },
                            modifier = Modifier.size(80.dp),
                            shape = RoundedCornerShape(40.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isTracking) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = if (state.isTracking) "추적 중지" else "추적 시작"
                            )
                        }

                        // Reset Button
                        OutlinedButton(
                            onClick = { viewModel.resetTracking() },
                            enabled = !state.isTracking && state.currentPoints.isNotEmpty(),
                            modifier = Modifier.size(80.dp),
                            shape = RoundedCornerShape(40.dp)
                        ) {
                            Text("리셋", fontSize = 16.sp)
                        }
                    }

                    if (state.currentPoints.isNotEmpty() && !state.isTracking) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showSaveDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("경로 저장")
                        }
                    }
                }
            }
        }

        // Saved Routes
        Text(
            "저장된 경로",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (state.routes.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "저장된 경로가 없습니다",
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(state.routes.sortedByDescending { it.createdAt }) { route ->
                    RouteItem(
                        route = route,
                        onDelete = { viewModel.deleteRoute(route.id) }
                    )
                }
            }
        }
    }

    if (showSaveDialog) {
        SaveRouteDialog(
            onDismiss = { showSaveDialog = false },
            onSave = { name ->
                viewModel.saveRoute(name)
                showSaveDialog = false
            }
        )
    }
}

@Composable
fun RouteItem(
    route: Route,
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
                        route.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(Date(route.createdAt)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "삭제")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "거리: ${TimeFormatter.formatDistance(route.distance)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "시간: ${TimeFormatter.formatTime(route.duration)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (expanded) {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    "포인트: ${route.points.size}개",
                    style = MaterialTheme.typography.bodySmall
                )
                if (route.points.isNotEmpty()) {
                    Text(
                        "시작: ${route.points.first().latitude}, ${route.points.first().longitude}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "종료: ${route.points.last().latitude}, ${route.points.last().longitude}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun SaveRouteDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var routeName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("경로 저장") },
        text = {
            OutlinedTextField(
                value = routeName,
                onValueChange = { routeName = it },
                label = { Text("경로 이름") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (routeName.isNotBlank()) {
                        onSave(routeName)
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
