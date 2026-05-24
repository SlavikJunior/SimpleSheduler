package com.github.slavikjunior.buildconfig.impl.di

import com.github.slavikjunior.buildconfig.api.BuildConfigProvider
import dagger.Component

@Component(modules = [BuildConfigProviderModule::class])
@BuildConfigProviderScope
interface BuildConfigProviderComponent {

    val buildConfigProvider: BuildConfigProvider
}