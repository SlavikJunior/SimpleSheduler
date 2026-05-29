package com.github.slavikjunior.search.impl.data.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class StationsListResponse(
    val countries: List<StationsCountry>
)

@Serializable
internal data class StationsCountry(
    val title: String,
    val regions: List<StationsRegion>
)

@Serializable
internal data class StationsRegion(
    val title: String,
    val settlements: List<StationsSettlement>
)

@Serializable
internal data class StationsSettlement(
    val title: String,
    val codes: StationCodes
)

@Serializable
internal data class StationCodes(
    @SerialName("yandex_code") val yandexCode: String? = null
)
