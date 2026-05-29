package com.github.slavikjunior.simplescheduler

import android.app.Application
import com.github.slavikjunior.buildconfig.impl.di.DaggerBuildConfigProviderComponent
import com.github.slavikjunior.database.di.DaggerCoreDatabaseComponent
import com.github.slavikjunior.di.DaggerCoreDiComponent
import com.github.slavikjunior.network.di.DaggerCoreNetworkComponent
import com.github.slavikjunior.search.impl.di.DaggerSearchFeatureComponent
import com.github.slavikjunior.search.impl.di.SearchFeatureComponent

class App : Application() {

    lateinit var searchFeatureComponent: SearchFeatureComponent

    override fun onCreate() {
        super.onCreate()

        val buildConfigComponent = DaggerBuildConfigProviderComponent.create()
        val diComponent = DaggerCoreDiComponent.create()
        val networkComponent = DaggerCoreNetworkComponent.builder()
            .buildConfigProvider(buildConfigComponent.buildConfigProvider)
            .appContext(this)
            .build()
        val databaseComponent = DaggerCoreDatabaseComponent.builder()
            .appContext(this)
            .build()

        searchFeatureComponent = DaggerSearchFeatureComponent.builder()
            .coreNetworkComponent(networkComponent)
            .coreDiComponent(diComponent)
            .coreDatabaseComponent(databaseComponent)
            .build()
    }
}
