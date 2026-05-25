package com.github.slavikjunior.search.impl.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.slavikjunior.common.Result
import com.github.slavikjunior.di.qualifiers.DispatcherIO
import com.github.slavikjunior.search.api.domain.model.SearchRequestModel
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.usecase.SearchUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

class SearchViewModel
@Inject constructor(
    private val searchUseCase: SearchUseCase,
    @DispatcherIO private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(
            selectedDate = Instant.fromEpochMilliseconds(System.currentTimeMillis())
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
        )
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onEvent(event: SearchUiStateEvent) {
        when (event) {
            is SearchUiStateEvent.FromChanged -> _uiState.update { it.copy(from = event.value) }
            is SearchUiStateEvent.ToChanged -> _uiState.update { it.copy(to = event.value) }
            is SearchUiStateEvent.DateSelected -> _uiState.update {
                it.copy(selectedDate = event.date, showDatePicker = false)
            }
            is SearchUiStateEvent.TransportTypeSelected -> _uiState.update {
                it.copy(transportType = event.type)
            }
            SearchUiStateEvent.SwapStations -> _uiState.update { it.copy(from = it.to, to = it.from) }
            SearchUiStateEvent.Search -> performSearch()
            SearchUiStateEvent.ShowDatePicker -> _uiState.update { it.copy(showDatePicker = true) }
            SearchUiStateEvent.HideDatePicker -> _uiState.update { it.copy(showDatePicker = false) }
            SearchUiStateEvent.DismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun performSearch() {
        val state = _uiState.value
        if (state.from.isBlank() || state.to.isBlank()) {
            _uiState.update { it.copy(error = "Введите станции отправления и назначения") }
            return
        }
        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isLoading = true, error = null, results = emptyList()) }
            val request = SearchRequestModel(
                transportType = state.transportType,
                date = state.selectedDate.toString(),
                from = state.from,
                to = state.to
            )
            handleResult(searchUseCase(request))
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun handleResult(result: Result<List<SearchResponseModel>>) {
        when (result) {
            is Result.Success -> _uiState.update {
                it.copy(isLoading = false, results = result.data, hasSearched = true)
            }
            is Result.Error -> _uiState.update {
                it.copy(
                    isLoading = false,
                    error = result.exception.message ?: "Неизвестная ошибка",
                    hasSearched = true
                )
            }
            Result.Loading -> Unit
        }
    }
}
