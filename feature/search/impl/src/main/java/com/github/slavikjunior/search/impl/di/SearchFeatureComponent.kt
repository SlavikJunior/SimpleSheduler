package com.github.slavikjunior.search.impl.di

import com.github.slavikjunior.di.CoreDiComponent
import com.github.slavikjunior.network.di.CoreNetworkComponent
import com.github.slavikjunior.search.impl.screen.SearchViewModel
import dagger.Component

@Component(
    modules = [SearchFeatureModule::class],
    dependencies = [CoreNetworkComponent::class, CoreDiComponent::class]
)
@SearchFeatureScope
interface SearchFeatureComponent {

    fun searchViewModel(): SearchViewModel

    @Component.Builder
    interface Builder {
        fun coreNetworkComponent(component: CoreNetworkComponent): Builder
        fun coreDiComponent(component: CoreDiComponent): Builder
        fun build(): SearchFeatureComponent
    }
}
