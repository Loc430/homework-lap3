package com.example.imagegallery

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromTagList(tags: List<String>): String = tags.joinToString(",")

    @TypeConverter
    fun toTagList(tagsString: String): List<String> =
        if (tagsString.isBlank()) emptyList() else tagsString.split(",")
}
