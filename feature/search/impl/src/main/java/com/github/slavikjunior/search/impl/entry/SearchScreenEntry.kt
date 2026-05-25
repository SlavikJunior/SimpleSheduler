package com.github.slavikjunior.search.impl.entry

import androidx.compose.runtime.remember
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.github.slavikjunior.search.api.route.SearchRoute
import com.github.slavikjunior.search.impl.di.SearchFeatureComponent
import com.github.slavikjunior.search.impl.screen.SearchScreen

fun EntryProviderScope<NavKey>.searchScreenEntry(component: SearchFeatureComponent) {
    entry<SearchRoute> {
        val viewModel = remember { component.searchViewModel() }
        SearchScreen(viewModel)
    }
}
