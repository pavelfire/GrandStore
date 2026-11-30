package com.vk.directop.grandstore.detailcard.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

class StringListConverter {
    private val json = Json

    @TypeConverter
    fun fromList(value: List<String>): String =
        json.encodeToString(ListSerializer(String.serializer()), value)

    @TypeConverter
    fun toList(value: String): List<String> =
        json.decodeFromString(ListSerializer(String.serializer()), value)
}
