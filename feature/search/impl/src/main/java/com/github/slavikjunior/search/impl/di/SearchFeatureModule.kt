package com.github.slavikjunior.search.impl.di

import com.github.slavikjunior.search.api.domain.repository.SearchRepository
import com.github.slavikjunior.search.api.domain.usecase.SearchUseCase
import com.github.slavikjunior.search.impl.data.repository.SearchRepositoryImpl
import com.github.slavikjunior.search.impl.data.repository.StationsRepositoryImpl
import com.github.slavikjunior.search.impl.data.service.SearchService
import com.github.slavikjunior.search.impl.data.service.StationsService
import com.github.slavikjunior.search.impl.domain.repository.StationsRepository
import com.github.slavikjunior.search.impl.domain.usecase.SearchUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import retrofit2.Retrofit

@Module
internal abstract class SearchFeatureModule {

    @Binds
    @SearchFeatureScope
    abstract fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository

    @Binds
    abstract fun bindSearchUseCase(impl: SearchUseCaseImpl): SearchUseCase

    @Binds
    @SearchFeatureScope
    abstract fun bindStationsRepository(impl: StationsRepositoryImpl): StationsRepository

    companion object {

        @Provides
        @SearchFeatureScope
        fun provideSearchService(retrofit: Retrofit): SearchService =
            retrofit.create(SearchService::class.java)

        @Provides
        @SearchFeatureScope
        fun provideStationsService(retrofit: Retrofit): StationsService =
            retrofit.create(StationsService::class.java)
    }
}
