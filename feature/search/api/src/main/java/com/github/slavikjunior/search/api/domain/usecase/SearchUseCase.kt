package com.github.slavikjunior.search.api.domain.usecase

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.search.api.domain.model.SearchRequestModel
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel

interface SearchUseCase {

    suspend operator fun invoke(searchRequestModel: SearchRequestModel): Result<List<SearchResponseModel>>
}