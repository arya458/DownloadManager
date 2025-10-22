package io.github.arya458.downloadmanager.data.db

import androidx.room.TypeConverter

class ListConverter {
    @TypeConverter
    fun fromString(value: String?): List<Long> {
        return value?.split(',')?.filter { it.isNotEmpty() }?.map { it.toLong() } ?: emptyList()
    }

    @TypeConverter
    fun fromList(list: List<Long>?): String {
        return list?.joinToString(",") ?: ""
    }
}
