package com.github.slavikjunior.search.impl.screen

import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.model.TransportType
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

private val Yellow = Color(0xFFFFDB4D)
private val DarkChip = Color(0xFF2B2B2B)

private fun today(): LocalDate =
    Instant.fromEpochMilliseconds(System.currentTimeMillis())
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(viewModel: SearchViewModel) {
    val state by viewModel.uiState.collectAsState()

    if (state.showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { viewModel.onEvent(SearchUiStateEvent.HideDatePicker) },
            confirmButton = {
                TextButton(onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val date = Instant.fromEpochMilliseconds(millis)
                            .toLocalDateTime(TimeZone.UTC).date
                        viewModel.onEvent(SearchUiStateEvent.DateSelected(date))
                    } else {
                        viewModel.onEvent(SearchUiStateEvent.HideDatePicker)
                    }
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(SearchUiStateEvent.HideDatePicker) }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Расписание пригородного и\nмеждугородного транспорта",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            item { SearchFormCard(state, viewModel) }

            item { DateSelector(state, viewModel) }

            item { TransportTypeSelector(state, viewModel) }

            item {
                Button(
                    onClick = { viewModel.onEvent(SearchUiStateEvent.Search) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Yellow),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "Найти",
                        color = Color.Black,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }

            when {
                state.isLoading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.error != null -> item {
                    ErrorCard(
                        message = state.error!!,
                        onDismiss = { viewModel.onEvent(SearchUiStateEvent.DismissError) }
                    )
                }

                state.results.isNotEmpty() -> {
                    items(state.results) { item ->
                        ScheduleRow(item)
                        HorizontalDivider()
                    }
                }

                state.hasSearched -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Рейсов не найдено", color = Color.Gray)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SearchFormCard(state: SearchUiState, viewModel: SearchViewModel) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            OutlinedTextField(
                value = state.from,
                onValueChange = { viewModel.onEvent(SearchUiStateEvent.FromChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Откуда (например, c213)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent
                )
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { viewModel.onEvent(SearchUiStateEvent.SwapStations) },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.LightGray, CircleShape)
                ) {
                    Text("⇅", fontSize = 16.sp)
                }
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            OutlinedTextField(
                value = state.to,
                onValueChange = { viewModel.onEvent(SearchUiStateEvent.ToChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Куда (например, c2)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun DateSelector(state: SearchUiState, viewModel: SearchViewModel) {
    val todayDate = today()
    val tomorrowDate = todayDate + DatePeriod(days = 1)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DateChip(
            label = "Сегодня",
            selected = state.selectedDate == todayDate,
            onClick = { viewModel.onEvent(SearchUiStateEvent.DateSelected(todayDate)) }
        )
        DateChip(
            label = "Завтра",
            selected = state.selectedDate == tomorrowDate,
            onClick = { viewModel.onEvent(SearchUiStateEvent.DateSelected(tomorrowDate)) }
        )
        DateChip(
            label = "Дата 📅",
            selected = state.selectedDate != todayDate && state.selectedDate != tomorrowDate,
            onClick = { viewModel.onEvent(SearchUiStateEvent.ShowDatePicker) }
        )
    }
}

@Composable
private fun DateChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) DarkChip else Color(0xFFF0F0F0)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            color = if (selected) Color.White else Color.Black,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun TransportTypeSelector(state: SearchUiState, viewModel: SearchViewModel) {
    val types = listOf(
        TransportType.ANY to "любой",
        TransportType.AIRPLANE to "✈",
        TransportType.TRAIN to "🚆",
        TransportType.COMMUTER_TRAIN to "🚂",
        TransportType.BUS to "🚌"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        types.forEach { (type, label) ->
            Surface(
                onClick = { viewModel.onEvent(SearchUiStateEvent.TransportTypeSelected(type)) },
                shape = RoundedCornerShape(8.dp),
                color = if (state.transportType == type) DarkChip else Color(0xFFF0F0F0)
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = if (state.transportType == type) Color.White else Color.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ScheduleRow(item: SearchResponseModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${item.timeStart} → ${item.timeEnd}",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = item.timeToRoad,
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = item.transportType.toEmoji(), fontSize = 14.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${item.from} → ${item.to}",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
private fun ErrorCard(message: String, onDismiss: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFEBEE),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Ошибка",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB71C1C)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = message, color = Color(0xFFB71C1C), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = Color(0xFFB71C1C))
            }
        }
    }
}

private fun TransportType.toEmoji(): String = when (this) {
    TransportType.AIRPLANE -> "✈"
    TransportType.TRAIN -> "🚆"
    TransportType.COMMUTER_TRAIN -> "🚂"
    TransportType.BUS -> "🚌"
    TransportType.ANY -> "🚦"
}
