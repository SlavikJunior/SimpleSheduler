package com.github.slavikjunior.search.impl.domain.repository

import com.github.slavikjunior.search.impl.domain.model.StationSuggestion
import kotlinx.coroutines.flow.Flow

internal interface StationsRepository {
    suspend fun loadIfNeeded()
    fun searchStations(query: String): Flow<List<StationSuggestion>>
}
