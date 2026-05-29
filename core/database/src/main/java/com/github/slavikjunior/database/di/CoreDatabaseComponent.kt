package com.github.slavikjunior.database.di

import android.content.Context
import androidx.room.Room
import com.github.slavikjunior.database.AppDatabase
import com.github.slavikjunior.database.dao.StationDao
import com.github.slavikjunior.di.qualifiers.AppContext
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Scope

@Scope
@Retention(AnnotationRetention.RUNTIME)
annotation class CoreDatabaseScope

@Component(modules = [CoreDatabaseModule::class])
@CoreDatabaseScope
interface CoreDatabaseComponent {

    val stationDao: StationDao

    @Component.Builder
    interface Builder {
        @[BindsInstance AppContext] fun appContext(@AppContext context: Context): Builder
        fun build(): CoreDatabaseComponent
    }
}

@Module
internal object CoreDatabaseModule {

    @[Provides CoreDatabaseScope]
    fun provideAppDatabase(@AppContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "app_database").build()

    @[Provides CoreDatabaseScope]
    fun provideStationDao(db: AppDatabase): StationDao = db.stationDao()
}
