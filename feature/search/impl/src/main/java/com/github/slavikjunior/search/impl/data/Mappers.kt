package com.github.slavikjunior.search.impl.data

import com.github.slavikjunior.search.api.domain.model.SearchRequestModel
import com.github.slavikjunior.search.api.domain.model.SearchResponseModel
import com.github.slavikjunior.search.api.domain.model.TransportType
import com.github.slavikjunior.search.impl.data.request.SearchRequest
import com.github.slavikjunior.search.impl.data.request.RequestTransportType
import com.github.slavikjunior.search.impl.data.response.IntervalSegment
import com.github.slavikjunior.search.impl.data.response.SearchResponse
import com.github.slavikjunior.search.impl.data.response.Segment
import kotlinx.datetime.LocalDateTime

internal fun SearchRequestModel.toSearchRequest(): SearchRequest {
    return SearchRequest(
        from = this.from,
        to = this.to,
        date = this.date,
        type = this.transportType.toTransportTypes()
    )
}

private fun TransportType.toTransportTypes(): RequestTransportType? = when (this) {
    TransportType.AIRPLANE -> RequestTransportType.PLANE
    TransportType.COMMUTER_TRAIN -> RequestTransportType.SUBURBAN
    TransportType.TRAIN -> RequestTransportType.TRAIN
    TransportType.BUS -> RequestTransportType.BUS
    TransportType.ANY -> null
}

internal fun SearchResponse.toSearchResponseModels(): List<SearchResponseModel> {
    return segments.map { it.toModel() } + intervalSegments.map { it.toModel() }
}

private fun Segment.toModel(): SearchResponseModel {
    val dep = departure.parseLocalDateTime()
    val arr = arrival.parseLocalDateTime()
    return SearchResponseModel(
        transportType = thread.transportType.toTransportType(),
        dateStart = dep.date.toString(),
        dateEnd = arr.date.toString(),
        from = from.title,
        to = to.title,
        timeStart = dep.time.toString().take(5),
        timeEnd = arr.time.toString().take(5),
        timeToRoad = duration.formatDuration()
    )
}

private fun IntervalSegment.toModel(): SearchResponseModel {
    val interval = thread.interval
    val begin = interval?.beginTime?.parseLocalDateTime()
    val end = interval?.endTime?.parseLocalDateTime()
    return SearchResponseModel(
        transportType = thread.transportType.toTransportType(),
        dateStart = begin?.date?.toString().orEmpty(),
        dateEnd = end?.date?.toString().orEmpty(),
        from = from.title,
        to = to.title,
        timeStart = begin?.time?.toString()?.take(5).orEmpty(),
        timeEnd = end?.time?.toString()?.take(5).orEmpty(),
        timeToRoad = duration.formatDuration()
    )
}

// Нормализуем строку перед парсингом:
// - пробел вместо "T": "2017-03-28 10:15:00" → "2017-03-28T10:15:00"
// - смещение часового пояса отбрасываем: "...+03:00" → "..."
// Время в строке уже является местным временем на станции, поэтому смещение не нужно.
private fun String.parseLocalDateTime(): LocalDateTime {
    val normalized = replace(" ", "T").substringBefore("+").trimEnd('Z')
    return LocalDateTime.parse(normalized)
}

private fun String.toTransportType(): TransportType = when (this) {
    "plane" -> TransportType.AIRPLANE
    "suburban" -> TransportType.COMMUTER_TRAIN
    "train" -> TransportType.TRAIN
    "bus" -> TransportType.BUS
    else -> TransportType.ANY
}

private fun Double.formatDuration(): String {
    val total = toLong()
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    return buildString {
        if (hours > 0) append("${hours}ч ")
        append("${minutes}мин")
    }
}
