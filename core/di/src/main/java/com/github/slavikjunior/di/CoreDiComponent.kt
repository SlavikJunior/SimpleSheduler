package com.github.slavikjunior.di

import com.github.slavikjunior.di.qualifiers.DispatcherDefault
import com.github.slavikjunior.di.qualifiers.DispatcherIO
import com.github.slavikjunior.di.qualifiers.DispatcherMain
import com.github.slavikjunior.di.qualifiers.DispatcherUnconfined
import dagger.Component
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Scope

@Scope
private annotation class CoreDiScope

@Component(
    modules = [CoreDiModule::class]
)
@CoreDiScope
interface CoreDiComponent {

    @get:DispatcherIO
    val dispatcherIO: CoroutineDispatcher

    @get:DispatcherDefault
    val dispatcherDefault: CoroutineDispatcher

    @get:DispatcherUnconfined
    val dispatcherUnconfined: CoroutineDispatcher

    @get:DispatcherMain
    val dispatcherMain: CoroutineDispatcher
}

@Module
internal object CoreDiModule {

    @[Provides CoreDiScope DispatcherIO]
    fun provideDispatcherIO(): CoroutineDispatcher = Dispatchers.IO

    @[Provides CoreDiScope DispatcherDefault]
    fun provideDispatcherDefault(): CoroutineDispatcher = Dispatchers.Default

    @[Provides CoreDiScope DispatcherUnconfined]
    fun provideDispatcherUnconfined(): CoroutineDispatcher = Dispatchers.Unconfined

    @[Provides CoreDiScope DispatcherMain]
    fun provideDispatcherMain(): CoroutineDispatcher = Dispatchers.Main
}