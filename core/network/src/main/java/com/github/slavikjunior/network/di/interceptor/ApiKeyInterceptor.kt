package com.github.slavikjunior.network.di.interceptor

import com.github.slavikjunior.buildconfig.api.BuildConfigProvider
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

internal class ApiKeyInterceptor
@Inject constructor(
    private val buildConfigProvider: BuildConfigProvider
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val url = chain.request().url.newBuilder()
            .addQueryParameter("apikey", buildConfigProvider.getYandexApiKey())
            .build()
        return chain.proceed(chain.request().newBuilder().url(url).build())
    }
}
