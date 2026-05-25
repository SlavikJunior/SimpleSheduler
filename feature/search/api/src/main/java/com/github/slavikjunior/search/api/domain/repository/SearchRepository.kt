package com.github.slavikjunior.search.api.domain.repository

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.search.api.domain.model.SearchRequestModel
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel

interface SearchRepository {

    suspend fun search(searchRequestModel: SearchRequestModel): Result<List<SearchResponseModel>>
}