package com.github.slavikjunior.search.api.domain.model

data class SearchRequestModel(
    val transportType: TransportType,
    val date: String, // ISO 8601
    val from: String,
    val to: String
)