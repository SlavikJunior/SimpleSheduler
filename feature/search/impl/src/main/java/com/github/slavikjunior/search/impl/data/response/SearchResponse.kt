package com.github.slavikjunior.search.impl.data.response

import com.github.slavikjunior.search.impl.data.request.SearchRequest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberProperties

@Serializable
internal data class Pagination(
    val total: Int,
    val limit: Int,
    val offset: Int
)

@Serializable
internal data class Station(
    val code: String,
    val title: String,
    @SerialName("popular_title") val popularTitle: String? = null,
    @SerialName("short_title") val shortTitle: String? = null,
    @SerialName("transport_type") val transportType: String,
    val type: String,
    @SerialName("station_type") val stationType: String? = null,
    @SerialName("station_type_name") val stationTypeName: String? = null
)

@Serializable
internal data class Codes(
    val icao: String? = null,
    val sirena: String? = null,
    val iata: String? = null
)

@Serializable
internal data class Carrier(
    val code: Int,
    val contacts: String? = null,
    val url: String? = null,
    @SerialName("logo_svg") val logoSvg: String? = null,
    val title: String,
    val phone: String? = null,
    val codes: Codes? = null,
    val address: String? = null,
    val logo: String? = null,
    val email: String? = null
)

@Serializable
internal data class ThreadInterval(
    val density: String,
    @SerialName("end_time") val endTime: String,
    @SerialName("begin_time") val beginTime: String
)

@Serializable
internal data class TransportSubtype(
    val color: String? = null,
    val code: String? = null,
    val title: String? = null
)

@Serializable
internal data class Thread(
    val uid: String,
    val title: String,
    val number: String,
    @SerialName("short_title") val shortTitle: String? = null,
    @SerialName("thread_method_link") val threadMethodLink: String? = null,
    val carrier: Carrier,
    @SerialName("transport_type") val transportType: String,
    val vehicle: String? = null,
    @SerialName("transport_subtype") val transportSubtype: TransportSubtype? = null,
    @SerialName("express_type") val expressType: String? = null,
    val interval: ThreadInterval? = null
)

@Serializable
internal data class Price(
    val cents: Int,
    val whole: Int
)

@Serializable
internal data class Place(
    val currency: String,
    val price: Price,
    val name: String? = null
)

@Serializable
internal data class TicketsInfo(
    @SerialName("et_marker") val etMarker: Boolean,
    val places: List<Place>
)

@Serializable
internal data class IntervalSegment(
    val from: Station,
    val thread: Thread,
    @SerialName("departure_platform") val departurePlatform: String,
    val stops: String,
    @SerialName("departure_terminal") val departureTerminal: String? = null,
    val to: Station,
    @SerialName("has_transfers") val hasTransfers: Boolean,
    @SerialName("tickets_info") val ticketsInfo: TicketsInfo? = null,
    val duration: Double,
    @SerialName("arrival_terminal") val arrivalTerminal: String? = null,
    @SerialName("start_date") val startDate: String,
    @SerialName("arrival_platform") val arrivalPlatform: String
)

@Serializable
internal data class Segment(
    val arrival: String,
    val departure: String,
    val from: Station,
    val to: Station,
    val thread: Thread,
    @SerialName("departure_platform") val departurePlatform: String,
    val stops: String,
    @SerialName("departure_terminal") val departureTerminal: String? = null,
    @SerialName("has_transfers") val hasTransfers: Boolean,
    @SerialName("tickets_info") val ticketsInfo: TicketsInfo? = null,
    val duration: Double,
    @SerialName("arrival_terminal") val arrivalTerminal: String? = null,
    @SerialName("start_date") val startDate: String,
    @SerialName("arrival_platform") val arrivalPlatform: String
)

@Serializable
internal data class SearchLocation(
    val code: String,
    val type: String,
    @SerialName("popular_title") val popularTitle: String,
    @SerialName("short_title") val shortTitle: String,
    val title: String
)

@Serializable
internal data class Search(
    val date: String,
    val from: SearchLocation,
    val to: SearchLocation
)

@Serializable
internal data class SearchResponse(
    val pagination: Pagination,
    @SerialName("interval_segments") val intervalSegments: List<IntervalSegment> = emptyList(),
    val segments: List<Segment>,
    val search: Search
)

internal fun SearchRequest.toQueryMap(): Map<String, String> {
    val map = mutableMapOf<String, String>()

    this::class.memberProperties.forEach { property ->

        val value = property.getter.call(this) ?: return@forEach
        val paramName = property.findAnnotation<SerialName>()?.value ?: property.name

        when (value) {
            is Enum<*> -> {
                val serialName = value::class.java
                    .getField(value.name)
                    .getAnnotation(SerialName::class.java)

                map[paramName] = serialName?.value ?: value.name.lowercase()
            }

            is List<*> ->
                map[paramName] = value.joinToString(",")

            is Boolean, is Number, is String ->
                map[paramName] = value.toString()

            else ->
                throw IllegalArgumentException(
                    "Don't know how to serialize field '$paramName' from ${this::class.simpleName}"
                )
        }
    }

    return map
}
