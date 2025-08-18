package com.seng303.runtrackr.composables

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.seng303.runtrackr.models.Run
import com.seng303.runtrackr.util.convertTimestampToReadableTime
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seng303.runtrackr.R
import com.seng303.runtrackr.viewmodels.HomeViewModel
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate.*
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.WeekFields

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAddRunClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onEditRunClick: (Run) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val runs by viewModel.runs.collectAsStateWithLifecycle()
    val goalDistance by viewModel.weeklyGoal.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Color(0xFFE9E5FD),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFE9E5FD)
                ),
                title = { Text("RunTrackr") },
                navigationIcon = {Icon(
                    painter = painterResource(R.drawable.running),
                    contentDescription = "App Icon",
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(36.dp),
                    tint = Color.Unspecified
                )},
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = {
                        Toast.makeText(context, "Feature coming soon!", Toast.LENGTH_SHORT).show()
                    } ) {
                        Icon(Icons.Default.DarkMode, contentDescription = "Toggle Theme")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddRunClick,
                containerColor = Color(0xFF977FB4),
                elevation = FloatingActionButtonDefaults.elevation()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Run")
            }
        }

    ) { padding ->
        val sortedRuns = runs.sortedByDescending { it.dateTime }
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(top = 16.dp)
        ) {

            // Summary card
            val weekFields = WeekFields.of(DayOfWeek.MONDAY, 1)
            val today = now()
            val startOfWeek = today.with(weekFields.dayOfWeek(), 1).atStartOfDay()
            val endOfWeek = startOfWeek.plusDays(6).with(LocalTime.MAX)

            val zone = ZoneId.systemDefault()
            val startInstant = startOfWeek.atZone(zone).toInstant()
            val endInstant = endOfWeek.atZone(zone).toInstant()

            val weeklyDistance = runs
                .filter {
                    val runInstant = Instant.ofEpochMilli(it.dateTime)
                    runInstant in startInstant..endInstant
                }.sumOf { it.distanceKm }


            WeeklySummaryCard(totalDistance = weeklyDistance, goalDistance = goalDistance)
            Spacer(modifier = Modifier.height(12.dp))


            // Graph
            val weeklyDistances = aggregateWeeklyDistances(sortedRuns, 12)
            WeeklyDistanceGraph(distances = weeklyDistances)
            Spacer(modifier = Modifier.height(12.dp))

            // Recent Runs Title
            Text("Recent Runs:", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .padding(vertical = 5.dp))
            Spacer(modifier = Modifier.height(8.dp))

            // List of runs
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sortedRuns) { run ->
                    RunCard(run, onEditRunClick)
                }
            }
        }
    }
}

@Composable
fun RunCard(run: Run, onEditRunClick: (Run) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF6))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Run on ${convertTimestampToReadableTime(run.dateTime)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${run.distanceKm} km • ${run.durationMinutes} min",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = {onEditRunClick(run)}) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit",
                        tint = Color(0xFF895BBE)
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklySummaryCard(totalDistance: Int, goalDistance: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF6))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                val progress = (totalDistance.toFloat() / goalDistance.toFloat()).coerceAtLeast(0f)
                Canvas(modifier = Modifier.size(80.dp)) {
                    drawCircle(
                        color = Color.LightGray,
                        style = Stroke(width = 8f)
                    )
                    drawArc(
                        color = Color(0xFF7F55B1),
                        startAngle = -90f,
                        sweepAngle = 360 * progress,
                        useCenter = false,
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )
                }
                Text(text = "${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text("Weekly Distance", style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp))
                Spacer(modifier = Modifier.height(10.dp))
                Text("$totalDistance / $goalDistance km", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp))
            }
        }
    }
}

@Composable
fun WeeklyDistanceGraph(distances: List<Double>) {
    if (distances.isEmpty()) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF6)),
        elevation = CardDefaults.cardElevation(6.dp)
    )
    { Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp)
    ) {
        val canvasHeight = size.height
        val maxDistance = distances.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
        val widthPerPoint = size.width / (distances.size - 1)
        val padding = 16.dp.toPx()
        val graphHeight = canvasHeight - 2 * padding

        val points = distances.mapIndexed { index, distance ->
            Offset(
                x = index * widthPerPoint,
                y = canvasHeight - padding - ((distance / maxDistance) * graphHeight).toFloat()
            )
        }


        // Draw shaded area
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(points.first().x, canvasHeight)
            points.forEach { (x, y) -> lineTo(x, y) }
            lineTo(points.last().x, canvasHeight)
            close()
        }
        drawPath(
            path = path,
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                colors = listOf(Color(0xFF5C14AF).copy(alpha = 0.4f), Color.Transparent)
            )
        )

        // Draw lines
        for (i in 0 until points.size - 1) {
            val (x1, y1) = points[i]
            val (x2, y2) = points[i + 1]
            drawLine(
                color = Color(0xC49B7EBD),
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = 6f
            )
        }

        // Draw hollow dots
        points.forEach { (x, y) ->
            drawCircle(
                color = Color(0xFF9B7EBD),
                radius = 11f,
                center = Offset(x, y)
            )
        }

    }
    }
}


fun aggregateWeeklyDistances(runs: List<Run>, weeks: Int = 12): List<Double> {
    val now = System.currentTimeMillis()
    val millisPerWeek = 7 * 24 * 60 * 60 * 1000L
    val weeklyTotals = MutableList(weeks) { 0.0 }

    runs.forEach { run ->
        val weeksAgo = ((now - run.dateTime) / millisPerWeek).toInt()
        if (weeksAgo in 0 until weeks) {
            weeklyTotals[weeks - 1 - weeksAgo] += run.distanceKm
        }
    }
    return weeklyTotals
}


@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val sampleRuns = listOf(
        Run(1, 5, 30, System.currentTimeMillis() - 12 * 7 * 24 * 60 * 60 * 1000L,""), // Week 1
        Run(2, 6, 35, System.currentTimeMillis() - 11 * 7 * 24 * 60 * 60 * 1000L,""), // Week 2
        Run(3, 6, 28, System.currentTimeMillis() - 10 * 7 * 24 * 60 * 60 * 1000L,""), // Week 3 dip
        Run(4, 7, 40, System.currentTimeMillis() - 9 * 7 * 24 * 60 * 60 * 1000L,""),  // Week 4
        Run(5, 8, 45, System.currentTimeMillis() - 8 * 7 * 24 * 60 * 60 * 1000L,""),  // Week 5
        Run(6, 6, 38, System.currentTimeMillis() - 7 * 7 * 24 * 60 * 60 * 1000L,""),  // Week 6 dip
        Run(7, 9, 50, System.currentTimeMillis() - 6 * 7 * 24 * 60 * 60 * 1000L,""),  // Week 7
        Run(8, 10, 55, System.currentTimeMillis() - 5 * 7 * 24 * 60 * 60 * 1000L,""), // Week 8
        Run(9, 8, 48, System.currentTimeMillis() - 4 * 7 * 24 * 60 * 60 * 1000L,""),  // Week 9 dip
        Run(10, 11, 60, System.currentTimeMillis() - 3 * 7 * 24 * 60 * 60 * 1000L,""), // Week 10
        Run(11, 12, 65, System.currentTimeMillis() - 2 * 7 * 24 * 60 * 60 * 1000L,""), // Week 11
        Run(12, 12, 55, System.currentTimeMillis() - 1 * 7 * 24 * 60 * 60 * 1000L,"")  // Week 12 dip
    )

    val homeViewModel: HomeViewModel = viewModel()

    HomeScreen(
        homeViewModel,
        onAddRunClick = {},
        onSettingsClick = {},
        onEditRunClick = {}
        )
}
