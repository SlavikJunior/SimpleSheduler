package com.github.slavikjunior.search.impl.screen

import com.github.slavikjunior.search.api.domain.model.TransportType
import kotlinx.datetime.LocalDate

sealed interface SearchUiStateEvent {
    data class FromChanged(val value: String) : SearchUiStateEvent
    data class ToChanged(val value: String) : SearchUiStateEvent
    data class DateSelected(val date: LocalDate) : SearchUiStateEvent
    data class TransportTypeSelected(val type: TransportType) : SearchUiStateEvent
    data object SwapStations : SearchUiStateEvent
    data object Search : SearchUiStateEvent
    data object ShowDatePicker : SearchUiStateEvent
    data object HideDatePicker : SearchUiStateEvent
    data object DismissError : SearchUiStateEvent
}
