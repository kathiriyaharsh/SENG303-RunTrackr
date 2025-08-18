package com.seng303.runtrackr.composables

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seng303.runtrackr.viewmodels.RunViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunDetailScreen(
    viewModel: RunViewModel,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val run by viewModel.currentRun.collectAsStateWithLifecycle()

    var distance by remember { mutableStateOf(run.distanceKm.toString()) }
    var duration by remember { mutableStateOf(run.durationMinutes.toString()) }
    var notes by remember { mutableStateOf(run.notes) }
    var date by remember { mutableStateOf(run.dateTime) }

    Scaffold(
        containerColor = Color(0xFFE9E5FD),
        topBar = {
            TopAppBar(
                title = { Text("Run Details") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF977FB4)
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val share = Intent().apply{
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "I ran ${run.distanceKm} km!! Can you believe it?")
                        }
                        share.type = "text/plain"
                        context.startActivity(share)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share Run")
                    }
                }
            )
        },
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(2.dp))
            DatePickerField(
                dateTime = date,
                onDateTimeSelected = { viewModel.updateDateTime(it) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(2.dp))
            OutlinedTextField(
                value = distance,
                onValueChange = {
                    distance = it
                    it.toIntOrNull()?.let { d -> viewModel.updateDistance(d) }
                },
                label = { Text("Distance (km)",style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(2.dp))
            OutlinedTextField(
                value = duration,
                onValueChange = {
                    duration = it
                    it.toIntOrNull()?.let { d -> viewModel.updateDuration(d)}
                },
                label = { Text("Duration (mins)",style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(2.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = {newVal ->
                    notes = newVal
                    viewModel.updateNotes(newVal)
                },
                label = { Text("Notes",style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = modifier
                .fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                ) {
                Button(
                    onClick = {
                        viewModel.saveRun { onSaveClick() }
                        Toast.makeText(context, "Run Updated", Toast.LENGTH_SHORT).show()},
                    modifier = Modifier.wrapContentWidth(),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 5.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF977FB4),
                        contentColor = Color(0xFF221823)
                    )
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save Run")
                    Text("Save Run",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                }

                Button(
                    onClick = {
                        viewModel.deleteRun { onDeleteClick() }
                        Toast.makeText(context, "Run Deleted", Toast.LENGTH_SHORT).show()},
                    modifier = Modifier.wrapContentWidth(),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 5.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red,
                        contentColor = Color(0xFF221823)),
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Run")
                    Text("Delete Run",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                }
            }
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun RunDetailScreenPreview() {
//    var distance by remember { mutableStateOf("5.0") }
//    var duration by remember { mutableStateOf("30") }
//    var notes by remember { mutableStateOf("Morning run") }
//    var date by remember { mutableStateOf("15/8/2025") }
//
//    RunDetailScreen(
//        run = Run(id = 1, distanceKm = 5, durationMinutes = 30, dateTime = System.currentTimeMillis()a,""),
//        onDistanceChange = { distance = it },
//        onDurationChange = { duration = it },
//        onNotesChange = { notes = it },
//        onDateChange = { date = it },
//        onSaveClick = {},
//        onDeleteClick = {},
//        onBackClick = {}
//    )
//}
