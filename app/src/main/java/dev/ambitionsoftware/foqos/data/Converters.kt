package dev.ambitionsoftware.foqos.data

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromIntList(value: List<Int>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toIntList(value: String): List<Int> {
        val listType = object : TypeToken<List<Int>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromBreakPeriodList(value: List<BreakPeriod>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toBreakPeriodList(value: String): List<BreakPeriod> {
        val listType = object : TypeToken<List<BreakPeriod>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromBlockingStrategy(value: BlockingStrategy): String {
        return value.name
    }

    @TypeConverter
    fun toBlockingStrategy(value: String): BlockingStrategy {
        return BlockingStrategy.valueOf(value)
    }
}
