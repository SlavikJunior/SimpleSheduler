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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.model.TransportType
import com.github.slavikjunior.search.impl.R
import com.github.slavikjunior.search.impl.domain.model.StationSuggestion
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private val Yellow = Color(0xFFFFDB4D)
private val DarkChip = Color(0xFF2B2B2B)

private fun today(): LocalDate =
    Instant.fromEpochMilliseconds(System.currentTimeMillis())
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchScreen(viewModel: SearchViewModel) {
    val state by viewModel.uiState.collectAsState()

    SearchScreenContent(state = state) { event -> viewModel.reduce(event) }
}

@Composable
private fun SearchScreenContent(
    state: SearchUiState,
    onEvent: (event: SearchUiStateEvent) -> Unit
) {

    if (state.showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { onEvent(SearchUiStateEvent.HideDatePicker) },
            confirmButton = {
                TextButton(onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val date = Instant.fromEpochMilliseconds(millis)
                            .toLocalDateTime(TimeZone.UTC).date
                        onEvent(SearchUiStateEvent.DateSelected(date))
                    } else onEvent(SearchUiStateEvent.HideDatePicker)
                }) { Text(stringResource(R.string.confirm_btn_label)) }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(SearchUiStateEvent.HideDatePicker) }) {
                    Text(stringResource(R.string.dismiss_btn_label))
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
                    text = stringResource(R.string.search_screen_label),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            item { SearchFormCard(state, onEvent) }

            item { DateSelector(state, onEvent) }

            item { TransportTypeSelector(state, onEvent) }

            item {
                Button(
                    onClick = { onEvent(SearchUiStateEvent.Search) },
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
                        message = state.error,
                        onDismiss = { onEvent(SearchUiStateEvent.DismissError) }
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
                        Text(stringResource(R.string.not_found_label), color = Color.Gray)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchFormCard(state: SearchUiState, onEvent: (event: SearchUiStateEvent) -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            StationField(
                query = state.fromQuery,
                suggestions = state.fromSuggestions,
                isDropdownVisible = state.isFromDropdownVisible,
                placeholder = stringResource(R.string.from_field_label),
                onQueryChange = { onEvent(SearchUiStateEvent.FromQueryChanged(it)) },
                onSuggestionSelected = { onEvent(SearchUiStateEvent.FromStationSelected(it)) }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { onEvent(SearchUiStateEvent.SwapStations) },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.LightGray, CircleShape)
                ) {
                    Text("⇅", fontSize = 16.sp)
                }
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            StationField(
                query = state.toQuery,
                suggestions = state.toSuggestions,
                isDropdownVisible = state.isToDropdownVisible,
                placeholder = stringResource(R.string.to_field_label),
                onQueryChange = { onEvent(SearchUiStateEvent.ToQueryChanged(it)) },
                onSuggestionSelected = { onEvent(SearchUiStateEvent.ToStationSelected(it)) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StationField(
    query: String,
    suggestions: List<StationSuggestion>,
    isDropdownVisible: Boolean,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    onSuggestionSelected: (StationSuggestion) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = isDropdownVisible,
        onExpandedChange = {}
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            placeholder = { Text(placeholder) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Color.Transparent
            )
        )
        ExposedDropdownMenu(
            expanded = isDropdownVisible,
            onDismissRequest = {}
        ) {
            suggestions.forEach { station ->
                DropdownMenuItem(
                    text = { Text(station.title) },
                    onClick = { onSuggestionSelected(station) }
                )
            }
        }
    }
}

@Composable
private fun DateSelector(state: SearchUiState, onEvent: (event: SearchUiStateEvent) -> Unit) {
    val todayDate = today()
    val tomorrowDate = todayDate + DatePeriod(days = 1)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DateChip(
            label = stringResource(R.string.today_button_label),
            selected = state.selectedDate == todayDate,
            onClick = { onEvent(SearchUiStateEvent.DateSelected(todayDate)) }
        )
        DateChip(
            label = stringResource(R.string.tommorow_button_label),
            selected = state.selectedDate == tomorrowDate,
            onClick = { onEvent(SearchUiStateEvent.DateSelected(tomorrowDate)) }
        )
        DateChip(
            label = stringResource(R.string.date_picker_button_label),
            selected = state.selectedDate != todayDate && state.selectedDate != tomorrowDate,
            onClick = { onEvent(SearchUiStateEvent.ShowDatePicker) }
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
private fun TransportTypeSelector(state: SearchUiState, onEvent: (event: SearchUiStateEvent) -> Unit) {
    val types = listOf(
        TransportType.ANY to stringResource(R.string.any_transport_type),
        TransportType.AIRPLANE to stringResource(R.string.airplane_transport_type),
        TransportType.TRAIN to stringResource(R.string.train_transport_type),
        TransportType.COMMUTER_TRAIN to stringResource(R.string.commuter_train_transport_type),
        TransportType.BUS to stringResource(R.string.bus_transport_type)
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        types.forEach { (type, label) ->
            Surface(
                onClick = { onEvent(SearchUiStateEvent.TransportTypeSelected(type)) },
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
                text = stringResource(R.string.shedule_row_time_label, item.timeStart, item.timeEnd),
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
                text = stringResource(R.string.shedule_row_label, item.from, item.to),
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
                text = stringResource(R.string.error_card_label),
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB71C1C)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = message, color = Color(0xFFB71C1C), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.error_card_close_button_label), color = Color(0xFFB71C1C))
            }
        }
    }
}

@Composable
private fun TransportType.toEmoji(): String = when (this) {
    TransportType.AIRPLANE -> stringResource(R.string.airplane_transport_type)
    TransportType.COMMUTER_TRAIN -> stringResource(R.string.commuter_train_transport_type)
    TransportType.TRAIN -> stringResource(R.string.train_transport_type)
    TransportType.BUS -> stringResource(R.string.bus_transport_type)
    TransportType.ANY -> stringResource(R.string.any_transport_type)
}

@Composable
@Preview
private fun SearchScreenContentPreview() = SearchScreenContent(
    state = SearchUiState(), onEvent = {})