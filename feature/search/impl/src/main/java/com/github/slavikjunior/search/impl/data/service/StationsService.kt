package com.github.slavikjunior.search.impl.data.service

import com.github.slavikjunior.search.impl.data.response.StationsListResponse
import retrofit2.http.GET
import retrofit2.http.Query

internal interface StationsService {

    @GET("v3.0/stations_list/")
    suspend fun getStationsList(@Query("lang") lang: String = "ru_RU"): StationsListResponse
}
