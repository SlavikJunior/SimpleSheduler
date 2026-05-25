package com.github.slavikjunior.search.impl.data.service

import com.github.slavikjunior.search.impl.data.response.SearchResponse
import retrofit2.http.GET
import retrofit2.http.QueryMap

internal interface SearchService {

    @GET("v3.0/search/")
    suspend fun search(@QueryMap searchRequest: Map<String, String>): SearchResponse
}