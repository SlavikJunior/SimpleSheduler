package com.github.slavikjunior.simplescheduler

import android.content.Context
import com.github.slavikjunior.di.qualifiers.AppContext
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
private annotation class AppScope

@Component
@AppScope
interface AppComponent {

    @AppContext val appContext: Context

    @Component.Builder
    interface Builder {
        @[BindsInstance AppContext] fun appContext(appContext: Context): Builder
        fun build(): AppComponent
    }
}