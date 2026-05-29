package com.github.slavikjunior.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stations",
    indices = [Index(value = ["title"])]
)
data class StationEntity(
    @PrimaryKey
    @ColumnInfo(name = "yandex_code") val yandexCode: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "country_title") val countryTitle: String
)
