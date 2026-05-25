package com.github.slavikjunior.search.api.domain.model

data class SearchResponseModel(
    val transportType: TransportType,
    val dateStart: String, // ISO 8601
    val dateEnd: String, // ISO 8601
    val from: String,
    val to: String,
    val timeStart: String,
    val timeEnd: String,
    val timeToRoad: String,
)
