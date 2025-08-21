package com.seng303.runtrackr.composables

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seng303.runtrackr.R
import com.seng303.runtrackr.ui.theme.LocalAppColors
import com.seng303.runtrackr.viewmodels.RunViewModel
import java.util.Calendar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRunScreen(
    viewModel: RunViewModel,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val run by viewModel.currentRun.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = LocalAppColors.current

    var distance by remember { mutableStateOf(run.distanceKm.toString()) }
    var duration by remember { mutableStateOf(run.durationMinutes.toString()) }
    var notes by remember { mutableStateOf(run.notes) }
    var date by remember { mutableStateOf(run.dateTime) }

    Scaffold(
        containerColor = colors.scaffold,
        topBar = {
            TopAppBar(
                title = { Text(context.getString(R.string.add_run)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.floatingAddRun
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Date and Time field
            Spacer(modifier = Modifier.height(2.dp))
            DatePickerField(
                dateTime = date,
                onDateTimeSelected = {newDate ->
                    date = newDate
                    viewModel.updateDateTime(newDate)},
                modifier = Modifier.fillMaxWidth()
            )
            // Distance field
            Spacer(modifier = Modifier.height(2.dp))
            OutlinedTextField(
                value = distance,
                onValueChange = {
                    distance = it
                    it.toIntOrNull()?.let { d -> viewModel.updateDistance(d) }},
                label = { Text("${context.getString(R.string.distance)} (${context.getString(R.string.km)})",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)) },
                modifier = Modifier.fillMaxWidth()
            )
            // Duration field
            Spacer(modifier = Modifier.height(2.dp))
            OutlinedTextField(
                value = duration,
                onValueChange = {
                    duration = it
                    it.toIntOrNull()?.let { d -> viewModel.updateDuration(d)}
                },
                label = { Text("${context.getString(R.string.duration)} (${context.getString(R.string.min)}s)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)) },
                modifier = Modifier.fillMaxWidth()
            )
            // Notes field
            Spacer(modifier = Modifier.height(2.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { newVal ->
                    notes = newVal
                    viewModel.updateNotes(newVal) },
                label = { Text(context.getString(R.string.notes),style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4
            )
            // Save Button
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    viewModel.saveRun { onSaveClick() }
                    Toast.makeText(context, context.getString(R.string.run_saved_successfully), Toast.LENGTH_SHORT).show()},
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth()
                    .align(Alignment.CenterHorizontally),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 5.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.floatingAddRun,
                    contentColor = colors.contentOfButton
                )
            ) {
                Icon(Icons.Default.Save, contentDescription = "Save Run")
                Spacer(Modifier.width(8.dp))
                Text(context.getString(R.string.save_run),
                    modifier = Modifier.padding(4.dp),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    color = colors.text)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    dateTime: Long,
    onDateTimeSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply { timeInMillis = dateTime }

    OutlinedTextField(
        value = android.text.format.DateFormat.format("dd/MM/yyyy HH:mm", calendar).toString(),
        onValueChange = {},
        label = { Text("Click to select Date & Time") },
        modifier = modifier.clickable {
            // DatePicker
            android.app.DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                    // TimePicker
                    android.app.TimePickerDialog(
                        context,
                        { _, hourOfDay, minute ->
                            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                            calendar.set(Calendar.MINUTE, minute)
                            calendar.set(Calendar.SECOND, 0)
                            onDateTimeSelected(calendar.timeInMillis)
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        false
                    ).show()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        },enabled = false,
    )
}