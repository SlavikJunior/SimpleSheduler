package com.github.slavikjunior.buildconfig.api

import java.util.concurrent.TimeUnit

interface BuildConfigProvider {

    fun getCallTimeOut(): Pair<Long, TimeUnit>

    fun getReadTimeOut(): Pair<Long, TimeUnit>

    fun getWriteTimeOut(): Pair<Long, TimeUnit>

    fun debugBuild(): Boolean

    fun getCacheSize(): Long

    fun getYandexApiKey(): String

    fun getYandexBaseUrl(): String
}