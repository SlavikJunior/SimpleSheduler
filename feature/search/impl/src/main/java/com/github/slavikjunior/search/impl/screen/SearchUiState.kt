package com.github.slavikjunior.search.impl.screen

import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.model.TransportType
import kotlinx.datetime.LocalDate

data class SearchUiState(
    val from: String = "",
    val to: String = "",
    val selectedDate: LocalDate = LocalDate(1970, 1, 1),
    val transportType: TransportType = TransportType.ANY,
    val isLoading: Boolean = false,
    val error: String? = null,
    val results: List<SearchResponseModel> = emptyList(),
    val hasSearched: Boolean = false,
    val showDatePicker: Boolean = false
)
