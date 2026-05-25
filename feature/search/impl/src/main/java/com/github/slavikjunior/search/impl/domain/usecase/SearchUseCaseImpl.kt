package com.github.slavikjunior.search.impl.domain.usecase

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.search.api.domain.model.SearchRequestModel
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.repository.SearchRepository
import com.github.slavikjunior.search.api.domain.usecase.SearchUseCase
import javax.inject.Inject

internal class SearchUseCaseImpl
@Inject constructor(
    private val repository: SearchRepository
) : SearchUseCase {

    override suspend fun invoke(searchRequestModel: SearchRequestModel): Result<List<SearchResponseModel>> = repository.search(searchRequestModel)
}