package com.github.slavikjunior.simplescheduler

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.github.slavikjunior.search.api.route.SearchRoute
import com.github.slavikjunior.search.impl.entry.searchScreenEntry
import com.github.slavikjunior.simplescheduler.ui.theme.SimpleSchedulerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as App

        setContent {
            SimpleSchedulerTheme {
                val backStack = rememberNavBackStack(SearchRoute)
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    entryProvider = entryProvider {
                        searchScreenEntry(app.searchFeatureComponent)
                    }
                )
            }
        }
    }
}
