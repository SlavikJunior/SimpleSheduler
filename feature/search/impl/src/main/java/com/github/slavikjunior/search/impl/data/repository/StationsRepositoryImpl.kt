package com.github.slavikjunior.search.impl.data.repository

import com.github.slavikjunior.database.dao.StationDao
import com.github.slavikjunior.database.entity.StationEntity
import com.github.slavikjunior.di.qualifiers.DispatcherIO
import com.github.slavikjunior.search.impl.data.service.StationsService
import com.github.slavikjunior.search.impl.domain.model.StationSuggestion
import com.github.slavikjunior.search.impl.domain.repository.StationsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class StationsRepositoryImpl @Inject constructor(
    private val stationsService: StationsService,
    private val stationDao: StationDao,
    @DispatcherIO private val ioDispatcher: CoroutineDispatcher
) : StationsRepository {

    override suspend fun loadIfNeeded() = withContext(ioDispatcher) {
        if (stationDao.count() > 0) return@withContext

        val response = stationsService.getStationsList()
        val entities = response.countries.flatMap { country ->
            country.regions.flatMap { region ->
                region.settlements.mapNotNull { settlement ->
                    val code = settlement.codes.yandexCode ?: return@mapNotNull null
                    StationEntity(
                        yandexCode = code,
                        title = settlement.title,
                        countryTitle = country.title
                    )
                }
            }
        }
        stationDao.insertAll(entities)
    }

    override fun searchStations(query: String): Flow<List<StationSuggestion>> =
        stationDao.searchByTitle(query).map { entities ->
            entities.map { StationSuggestion(title = it.title, code = it.yandexCode) }
        }
}
