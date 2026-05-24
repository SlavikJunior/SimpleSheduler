package com.github.slavikjunior.buildconfig.impl.di

import com.github.slavikjunior.buildconfig.api.BuildConfigProvider
import com.github.slavikjunior.buildconfig.impl.impl.BuildConfigProviderImpl
import dagger.Binds
import dagger.Module

@Module
internal interface BuildConfigProviderModule {

    @[Binds BuildConfigProviderScope]
    fun bindBuildConfigProvider(target: BuildConfigProviderImpl): BuildConfigProvider
}