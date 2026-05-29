package com.github.slavikjunior.search.impl.screen

import com.github.slavikjunior.search.api.domain.model.TransportType
import com.github.slavikjunior.search.impl.domain.model.StationSuggestion
import kotlinx.datetime.LocalDate

sealed interface SearchUiStateEvent {
    data class FromQueryChanged(val value: String) : SearchUiStateEvent
    data class ToQueryChanged(val value: String) : SearchUiStateEvent
    data class FromStationSelected(val station: StationSuggestion) : SearchUiStateEvent
    data class ToStationSelected(val station: StationSuggestion) : SearchUiStateEvent
    data class DateSelected(val date: LocalDate) : SearchUiStateEvent
    data class TransportTypeSelected(val type: TransportType) : SearchUiStateEvent
    data object SwapStations : SearchUiStateEvent
    data object Search : SearchUiStateEvent
    data object ShowDatePicker : SearchUiStateEvent
    data object HideDatePicker : SearchUiStateEvent
    data object DismissError : SearchUiStateEvent
}
