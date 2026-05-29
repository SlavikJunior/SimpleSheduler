package com.github.slavikjunior.search.impl.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.slavikjunior.common.Result
import com.github.slavikjunior.di.qualifiers.DispatcherIO
import com.github.slavikjunior.search.api.domain.model.SearchRequestModel
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.usecase.SearchUseCase
import com.github.slavikjunior.search.impl.domain.repository.StationsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SearchViewModel @Inject internal constructor(
    private val searchUseCase: SearchUseCase,
    private val stationsRepository: StationsRepository,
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

    private val fromQueryFlow = MutableStateFlow("")
    private val toQueryFlow = MutableStateFlow("")

    init {
        viewModelScope.launch(ioDispatcher) {
            stationsRepository.loadIfNeeded()
        }

        viewModelScope.launch {
            fromQueryFlow
                .debounce(300)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    if (query.length < 2) flowOf(emptyList())
                    else stationsRepository.searchStations(query)
                }
                .collect { suggestions ->
                    _uiState.update {
                        it.copy(
                            fromSuggestions = suggestions,
                            isFromDropdownVisible = suggestions.isNotEmpty()
                        )
                    }
                }
        }

        viewModelScope.launch {
            toQueryFlow
                .debounce(300)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    if (query.length < 2) flowOf(emptyList())
                    else stationsRepository.searchStations(query)
                }
                .collect { suggestions ->
                    _uiState.update {
                        it.copy(
                            toSuggestions = suggestions,
                            isToDropdownVisible = suggestions.isNotEmpty()
                        )
                    }
                }
        }
    }

    fun reduce(event: SearchUiStateEvent) {
        when (event) {
            is SearchUiStateEvent.FromQueryChanged -> {
                _uiState.update { it.copy(fromQuery = event.value, fromCode = "") }
                fromQueryFlow.value = event.value
            }
            is SearchUiStateEvent.ToQueryChanged -> {
                _uiState.update { it.copy(toQuery = event.value, toCode = "") }
                toQueryFlow.value = event.value
            }
            is SearchUiStateEvent.FromStationSelected -> {
                _uiState.update {
                    it.copy(
                        fromQuery = event.station.title,
                        fromCode = event.station.code,
                        fromSuggestions = emptyList(),
                        isFromDropdownVisible = false
                    )
                }
            }
            is SearchUiStateEvent.ToStationSelected -> {
                _uiState.update {
                    it.copy(
                        toQuery = event.station.title,
                        toCode = event.station.code,
                        toSuggestions = emptyList(),
                        isToDropdownVisible = false
                    )
                }
            }
            is SearchUiStateEvent.DateSelected -> _uiState.update {
                it.copy(selectedDate = event.date, showDatePicker = false)
            }
            is SearchUiStateEvent.TransportTypeSelected -> _uiState.update {
                it.copy(transportType = event.type)
            }
            SearchUiStateEvent.SwapStations -> _uiState.update {
                it.copy(
                    fromQuery = it.toQuery,
                    toQuery = it.fromQuery,
                    fromCode = it.toCode,
                    toCode = it.fromCode
                )
            }
            SearchUiStateEvent.Search -> performSearch()
            SearchUiStateEvent.ShowDatePicker -> _uiState.update { it.copy(showDatePicker = true) }
            SearchUiStateEvent.HideDatePicker -> _uiState.update { it.copy(showDatePicker = false) }
            SearchUiStateEvent.DismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun performSearch() {
        val state = _uiState.value
        if (state.fromCode.isBlank() || state.toCode.isBlank()) {
            _uiState.update { it.copy(error = "Выберите станции из списка подсказок") }
            return
        }
        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isLoading = true, error = null, results = emptyList()) }
            val request = SearchRequestModel(
                transportType = state.transportType,
                date = state.selectedDate.toString(),
                from = state.fromCode,
                to = state.toCode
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
