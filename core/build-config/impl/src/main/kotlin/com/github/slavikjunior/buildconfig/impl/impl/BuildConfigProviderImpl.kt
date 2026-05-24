package com.github.slavikjunior.buildconfig.impl.impl

import com.github.slavikjunior.buildconfig.api.BuildConfigProvider
import com.github.slavikjunior.buildconfig.impl.BuildConfig
import java.util.concurrent.TimeUnit
import javax.inject.Inject

internal class BuildConfigProviderImpl @Inject constructor() : BuildConfigProvider {

    override fun getCallTimeOut(): Pair<Long, TimeUnit> {
        val sec = BuildConfig.CALL_TIMEOUT_SEC.toLong()
        return sec to TimeUnit.SECONDS
    }

    override fun getReadTimeOut(): Pair<Long, TimeUnit> {
        val sec = BuildConfig.READ_TIMEOUT_SEC.toLong()
        return sec to TimeUnit.SECONDS
    }

    override fun getWriteTimeOut(): Pair<Long, TimeUnit> {
        val sec = BuildConfig.WRITE_TIMEOUT_SEC.toLong()
        return sec to TimeUnit.SECONDS
    }

    override fun debugBuild() = BuildConfig.DEBUG

    override fun getCacheSize(): Long = BuildConfig.CACHE_SIZE.toLong()

    override fun getYandexApiKey(): String = BuildConfig.YANDEX_API_KEY

    override fun getYandexBaseUrl(): String = BuildConfig.YANDEX_BASE_URL
}