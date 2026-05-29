package com.github.slavikjunior.search.impl.data.repository

import android.util.Log
import com.github.slavikjunior.common.Result
import com.github.slavikjunior.common.asErrorResult
import com.github.slavikjunior.common.asSuccessResult
import com.github.slavikjunior.search.api.domain.model.SearchRequestModel
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.repository.SearchRepository
import com.github.slavikjunior.search.impl.data.response.toQueryMap
import com.github.slavikjunior.search.impl.data.service.SearchService
import com.github.slavikjunior.search.impl.data.toSearchRequest
import com.github.slavikjunior.search.impl.data.toSearchResponseModels
import javax.inject.Inject

internal class SearchRepositoryImpl
@Inject constructor(
    private val searchService: SearchService
) : SearchRepository {

    override suspend fun search(searchRequestModel: SearchRequestModel): Result<List<SearchResponseModel>> {
        return try {
            val req = searchRequestModel.toSearchRequest()
            val resp = searchService.search(req.toQueryMap())
            resp.toSearchResponseModels().asSuccessResult()
        } catch (cause: Exception) {
            Log.e("SearchRepositoryImpl", "exception: $cause")

            cause.asErrorResult()
        }
    }
}