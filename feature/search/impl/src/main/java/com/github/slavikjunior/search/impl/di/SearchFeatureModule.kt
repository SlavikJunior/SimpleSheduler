package com.github.slavikjunior.search.impl.di

import com.github.slavikjunior.search.api.domain.repository.SearchRepository
import com.github.slavikjunior.search.api.domain.usecase.SearchUseCase
import com.github.slavikjunior.search.impl.data.repository.SearchRepositoryImpl
import com.github.slavikjunior.search.impl.data.service.SearchService
import com.github.slavikjunior.search.impl.domain.usecase.SearchUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import retrofit2.Retrofit

@Module
internal abstract class SearchFeatureModule {

    @Binds
    @SearchFeatureScope
    abstract fun bindRepository(impl: SearchRepositoryImpl): SearchRepository

    @Binds
    @SearchFeatureScope
    abstract fun bindUseCase(impl: SearchUseCaseImpl): SearchUseCase

    companion object {

        @Provides
        @SearchFeatureScope
        fun provideSearchService(retrofit: Retrofit): SearchService =
            retrofit.create(SearchService::class.java)
    }
}
