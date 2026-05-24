package com.nejiwwkr.chatwithdeepseek.fork.data.local.entity

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import java.util.Date

class DateConverter {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}

class ChatMessageListConverter {
    private val gson = Gson()

    @TypeConverter
    fun fromString(value: String): List<ChatMessage> {
        val listType = object : TypeToken<List<ChatMessage>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromList(list: List<ChatMessage>): String {
        return gson.toJson(list)
    }
}
