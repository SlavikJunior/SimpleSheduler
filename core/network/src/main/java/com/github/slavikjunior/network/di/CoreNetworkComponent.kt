package com.github.slavikjunior.network.di

import android.content.Context
import com.github.slavikjunior.buildconfig.api.BuildConfigProvider
import com.github.slavikjunior.di.qualifiers.AppContext
import com.github.slavikjunior.network.di.interceptor.ApiKeyInterceptor
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Scope

@Scope
private annotation class CoreNetworkScope

@Component(
    modules = [CoreNetworkModule::class]
)
@CoreNetworkScope
interface CoreNetworkComponent {

    val retrofit: Retrofit

    @Component.Builder
    interface Builder {
        @BindsInstance fun buildConfigProvider(buildConfigProvider: BuildConfigProvider): Builder
        @[BindsInstance AppContext] fun appContext(@AppContext appContext: Context): Builder
        fun build(): CoreNetworkComponent
    }
}

@Module
internal object CoreNetworkModule {

    @[Provides CoreNetworkScope]
    fun provideJson() = Json {
        ignoreUnknownKeys = true
        explicitNulls = true
        encodeDefaults = true
        decodeEnumsCaseInsensitive = true
        coerceInputValues = true
    }

    @[Provides CoreNetworkScope]
    fun provideOkHttp(
        buildConfigProvider: BuildConfigProvider,
        apiKeyInterceptor: ApiKeyInterceptor,
        @AppContext appContext: Context
    ): OkHttpClient {
        val cacheFile = File(appContext.cacheDir, "yandex-cache")
        val okhttpCache: Cache = Cache(cacheFile, buildConfigProvider.getCacheSize())

        val callTimeout = buildConfigProvider.getCallTimeOut().component1()
        val readTimeout = buildConfigProvider.getReadTimeOut().component1()
        val writeTimeout = buildConfigProvider.getWriteTimeOut().component1()

        return OkHttpClient.Builder()
            .callTimeout(callTimeout, TimeUnit.SECONDS)
            .readTimeout(readTimeout, TimeUnit.SECONDS)
            .writeTimeout(writeTimeout, TimeUnit.SECONDS)
            .addNetworkInterceptor(apiKeyInterceptor)
            .addNetworkInterceptor(HttpLoggingInterceptor().apply {
                level = if (buildConfigProvider.debugBuild()) HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
            })
            .cache(okhttpCache)
            .build()
    }

    @[Provides CoreNetworkScope]
    fun provideRetrofit(
        buildConfigProvider: BuildConfigProvider,
        okHttpClient: OkHttpClient,
        json: Json
    ) : Retrofit {
        return Retrofit.Builder()
            .baseUrl(buildConfigProvider.getYandexBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }
}