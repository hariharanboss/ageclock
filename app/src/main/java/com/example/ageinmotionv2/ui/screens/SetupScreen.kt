package com.example.ageinmotionv2.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    isDarkTheme: Boolean,
    initialDate: LocalDate?,
    initialTime: LocalTime?,
    onThemeToggle: () -> Unit,
    onContinue: (LocalDate, LocalTime?) -> Unit,
    canCancel: Boolean = false,
    onCancel: () -> Unit = {}
) {
    if (canCancel) {
        BackHandler(onBack = onCancel)
    }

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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val minContentHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .heightIn(min = minContentHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                // ─────────────────────────────
                // TOP BAR: CANCEL (if editing) + THEME SWITCH
                // ─────────────────────────────

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (canCancel) Arrangement.SpaceBetween else Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (canCancel) {
                        TextButton(onClick = onCancel) {
                            Text("Cancel")
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                }

                // ─────────────────────────────
                // MAIN CONTENT
                // ─────────────────────────────

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = "AgeClock",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "When did your journey begin?",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(28.dp)
                    )

                    // ─────────────────────────
                    // BIRTH DATE
                    // ─────────────────────────

                    OutlinedButton(
                        onClick = {
                            showDatePicker = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {

                        Text(
                            text = selectedDate?.format(dateFormatter)
                                ?: "Select birth date"
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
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
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = selectedTime?.format(timeFormatter)
                                    ?: "Add birth time (optional)",
                                maxLines = 1
                            )
                        }

                        if (selectedTime != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = {
                                    selectedTime = null
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Reset")
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(24.dp)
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {

                        Text("Continue")
                    }
                }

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
        val todayEndMillis = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState =
            rememberDatePickerState(
                initialSelectedDateMillis = initialMillis,
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        return utcTimeMillis <= todayEndMillis
                    }

                    override fun isSelectableYear(year: Int): Boolean {
                        return year <= LocalDate.now().year
                    }
                }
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