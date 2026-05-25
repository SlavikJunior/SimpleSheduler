package com.github.slavikjunior.search.impl.data.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal enum class SearchRequestFormat { JSON, XML }

internal enum class TransportTypes {
    PLANE,
    TRAIN,
    SUBURBAN,
    BUS,
    WATER,
    HELICOPTER
}

internal enum class System {
    YANDEX,
    IATA,
    SIRENA,
    EXPRESS,
    ESR
}

internal enum class ShowSystem {
    YANDEX,
    ESR
}

@Serializable
internal data class SearchRequest(
    val from: String,
    val to: String,
    val format: SearchRequestFormat = SearchRequestFormat.JSON,
    val lang: String? = null,
    val apikey: String? = null,
    val date: String? = null,
    @SerialName("transport_types") val type: TransportTypes? = null,
    val system: System = System.YANDEX,
    @SerialName("show_systems") val showSystem: ShowSystem = ShowSystem.YANDEX,
    val offset: Int = 0,
    val limit: Int = 100,
    @SerialName("add_days_mask") val addDaysMask: Boolean = false,
    val transfers: Boolean = false
)