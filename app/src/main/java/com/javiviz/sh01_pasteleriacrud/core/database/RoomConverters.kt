package com.javiviz.sh01_pasteleriacrud.core.database

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

class RoomConverters {

    @TypeConverter
    fun intListToJson(valores: List<Int>): String = Json.encodeToString(valores)

    @TypeConverter
    fun jsonToIntList(raw: String): List<Int> =
        if (raw.isBlank()) emptyList() else Json.decodeFromString(raw)

    @TypeConverter
    fun stringListToJson(valores: List<String>): String = Json.encodeToString(valores)

    @TypeConverter
    fun jsonToStringList(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else Json.decodeFromString(raw)
}
