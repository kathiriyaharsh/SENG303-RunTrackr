package com.seng303.runtrackr.composables

import android.content.res.Configuration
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seng303.runtrackr.R
import com.seng303.runtrackr.ui.theme.LocalAppColors
import com.seng303.runtrackr.util.aggregateWeeklyDistances
import com.seng303.runtrackr.viewmodels.HomeViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAddRunClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onModeClick: () -> Unit,
    onEditRunClick: (Run) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalAppColors.current
    val configuration = LocalConfiguration.current

    val runs by viewModel.runs.collectAsStateWithLifecycle()
    val goalDistance by viewModel.weeklyGoal.collectAsStateWithLifecycle()
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        containerColor = colors.scaffold,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.scaffold
                ),
                title = { Text(context.getString(R.string.app_name)) },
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
                    IconButton(onClick = onModeClick) {
                        Icon(Icons.Default.DarkMode, contentDescription = "Dark/Light Mode")
                    }
                }
            )
        },
        // Add run Button
        floatingActionButton = {
            FloatingActionButton(onClick = onAddRunClick,
                containerColor = colors.topBar,
                elevation = FloatingActionButtonDefaults.elevation()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Run")
            }
        }
    ) { innerPadding ->
        val sortedRuns = runs.sortedByDescending { it.dateTime }
        if (isLandscape) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(top = 4.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Graph
                WeeklyDistanceGraph(sortedRunList = sortedRuns)
                Spacer(modifier = Modifier.height(26.dp))

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .width(235.dp)
                    ) {
                        // Summary card
                        WeeklySummaryCard(runs = runs, goalDistance = goalDistance)
                    }

                    Column (
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Recent Runs
                        Text(
                            context.getString(R.string.recent_runs), style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        // List of runs
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(sortedRuns.size * 120.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            items(sortedRuns) { run ->
                                RunCard(run, onEditRunClick)
                            }
                        }
                    }

                }
            }
        } else {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(top = 16.dp)
            ) {
                // Summary card
                WeeklySummaryCard(runs = runs, goalDistance = goalDistance)
                Spacer(modifier = Modifier.height(12.dp))

                // Graph
                WeeklyDistanceGraph(sortedRunList = sortedRuns)
                Spacer(modifier = Modifier.height(12.dp))

                // Recent Runs
                Text(context.getString(R.string.recent_runs), style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .padding(vertical = 5.dp),
                    color = colors.text)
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
}

@Composable
fun RunCard(run: Run, onEditRunClick: (Run) -> Unit) {

    val context = LocalContext.current
    val colors = LocalAppColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardContainer)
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
                    text = "${context.getString(R.string.run_on)} ${convertTimestampToReadableTime(run.dateTime)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text
                )
                Text(
                    text = "${run.distanceKm} ${context.getString(R.string.km)} • ${run.durationMinutes} ${context.getString(R.string.min)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.text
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
                        tint = colors.editButton
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklySummaryCard(runs: List<Run>, goalDistance: Int) {

    val context = LocalContext.current
    val colors = LocalAppColors.current

    // Getting calender and setting it to first week of the day, Monday
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        timeInMillis = System.currentTimeMillis()
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val startOfWeekMillis = calendar.timeInMillis

    // Now setting it to last week of the day, Sunday
    calendar.add(Calendar.DAY_OF_MONTH, 6)
    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    calendar.set(Calendar.SECOND, 59)
    calendar.set(Calendar.MILLISECOND, 999)

    val endOfWeekMillis = calendar.timeInMillis

    // Total distance from monday to sunday
    val totalDistance = runs
        .filter { it.dateTime in startOfWeekMillis..endOfWeekMillis }
        .sumOf { it.distanceKm }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardContainer)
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
                        color = colors.progressCircle,
                        startAngle = -90f,
                        sweepAngle = 360 * progress,
                        useCenter = false,
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )
                }
                Text(text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text)
            }

            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(context.getString(R.string.weekly_distance),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp),
                    color = colors.text)
                Spacer(modifier = Modifier.height(10.dp))
                Text("$totalDistance / $goalDistance ${context.getString(R.string.km)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = colors.text)
            }
        }
    }
}

@Composable
fun WeeklyDistanceGraph(sortedRunList: List<Run>) {

    val colors = LocalAppColors.current
    val distances = aggregateWeeklyDistances(sortedRunList, 12)
    if (distances.isEmpty()) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardContainer),
        elevation = CardDefaults.cardElevation(6.dp)
    )
    { Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp)
    ) {
        // Graph made with help of AI with modification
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
                colors = listOf(colors.graphShadow.copy(alpha = 0.4f), Color.Transparent)
            )
        )
        // Draw lines
        for (i in 0 until points.size - 1) {
            val (x1, y1) = points[i]
            val (x2, y2) = points[i + 1]
            drawLine(
                color = colors.graphLine,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = 6f
            )
        }
        // Draw hollow dots
        points.forEach { (x, y) ->
            drawCircle(
                color = colors.graphLine,
                radius = 11f,
                center = Offset(x, y)
            )
        }
    }
    }
}