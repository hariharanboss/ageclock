package com.example.ageinmotionv2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    isDarkTheme: Boolean,
    initialDate: LocalDate?,
    initialTime: LocalTime?,
    onThemeToggle: () -> Unit,
    onContinue: (LocalDate, LocalTime?) -> Unit
) {

    var selectedDate by remember {
        mutableStateOf(initialDate)
    }

    var selectedTime by remember {
        mutableStateOf(initialTime)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var showTimePicker by remember {
        mutableStateOf(false)
    }

    val dateFormatter =
        DateTimeFormatter.ofPattern("dd MMMM yyyy")

    val timeFormatter =
        DateTimeFormatter.ofPattern("hh:mm a")

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp)
            ) {

            // ─────────────────────────────
            // THEME SWITCH
            // ─────────────────────────────

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = if (isDarkTheme) "Dark" else "Light",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(
                    modifier = Modifier.size(8.dp)
                )

                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = {
                        onThemeToggle()
                    }
                )
            }

        // ─────────────────────────────
        // MAIN CONTENT
        // ─────────────────────────────

        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "AgeClock",
                fontSize = 28.sp
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "When did your journey begin?",
                fontSize = 18.sp
            )

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            // ─────────────────────────
            // BIRTH DATE
            // ─────────────────────────

            OutlinedButton(
                onClick = {
                    showDatePicker = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = selectedDate?.format(dateFormatter)
                        ?: "Select birth date"
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // ─────────────────────────
            // BIRTH TIME
            // ─────────────────────────

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        showTimePicker = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = selectedTime?.format(timeFormatter)
                            ?: "Add birth time (optional)"
                    )
                }

                if (selectedTime != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = {
                            selectedTime = null
                        }
                    ) {
                        Text("Reset")
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            // ─────────────────────────
            // CONTINUE
            // ─────────────────────────

            Button(
                onClick = {

                    selectedDate?.let { date ->

                        onContinue(
                            date,
                            selectedTime
                        )
                    }
                },
                enabled = selectedDate != null,
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Continue")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "v${com.example.ageinmotionv2.BuildConfig.VERSION_NAME} (Build ${com.example.ageinmotionv2.BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    // ─────────────────────────────────
    // DATE PICKER
    // ─────────────────────────────────

    if (showDatePicker) {

        val initialMillis = selectedDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        val datePickerState =
            rememberDatePickerState(
                initialSelectedDateMillis = initialMillis
            )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        val selectedMillis =
                            datePickerState.selectedDateMillis

                        if (selectedMillis != null) {

                            selectedDate =
                                Instant
                                    .ofEpochMilli(selectedMillis)
                                    .atZone(
                                        ZoneOffset.UTC
                                    )
                                    .toLocalDate()
                        }

                        showDatePicker = false
                    }
                ) {

                    Text("OK")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        ) {

            DatePicker(
                state = datePickerState
            )
        }
    }

    // ─────────────────────────────────
    // TIME PICKER
    // ─────────────────────────────────

    if (showTimePicker) {

        val timePickerState =
            rememberTimePickerState(
                initialHour = selectedTime?.hour ?: 0,
                initialMinute = selectedTime?.minute ?: 0,
                is24Hour = false
            )

        TimePickerDialog(

            onDismissRequest = {
                showTimePicker = false
            },

            title = {
                Text("Select birth time")
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        selectedTime =
                            LocalTime.of(
                                timePickerState.hour,
                                timePickerState.minute
                            )

                        showTimePicker = false
                    }
                ) {

                    Text("OK")
                }
            },

            dismissButton = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedTime != null) {
                        TextButton(
                            onClick = {
                                selectedTime = null
                                showTimePicker = false
                            }
                        ) {
                            Text(
                                text = "Reset",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            showTimePicker = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            }
        ) {

            TimePicker(
                state = timePickerState
            )
        }
    }
}
}
}