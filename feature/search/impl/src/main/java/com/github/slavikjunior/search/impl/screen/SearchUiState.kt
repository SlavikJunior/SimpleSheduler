package com.github.slavikjunior.search.impl.screen

import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.model.TransportType
import com.github.slavikjunior.search.impl.domain.model.StationSuggestion
import kotlinx.datetime.LocalDate

data class SearchUiState(
    val fromQuery: String = "",
    val toQuery: String = "",
    val fromCode: String = "",
    val toCode: String = "",
    val fromSuggestions: List<StationSuggestion> = emptyList(),
    val toSuggestions: List<StationSuggestion> = emptyList(),
    val isFromDropdownVisible: Boolean = false,
    val isToDropdownVisible: Boolean = false,
    val selectedDate: LocalDate = LocalDate(1970, 1, 1),
    val transportType: TransportType = TransportType.ANY,
    val isLoading: Boolean = false,
    val error: String? = null,
    val results: List<SearchResponseModel> = emptyList(),
    val hasSearched: Boolean = false,
    val showDatePicker: Boolean = false
)
