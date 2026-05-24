package com.nejiwwkr.chatwithdeepseek.fork.data.local.dao

import androidx.room.*
import com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.ChatHistory

import kotlinx.coroutines.flow.Flow

@Dao
interface ChatHistoryDao {
    @Query("SELECT * FROM chat_histories ORDER BY updatedAt DESC")
    fun getAllHistories(): Flow<List<ChatHistory>>

    @Query("SELECT * FROM chat_histories WHERE id = :id")
    suspend fun getHistoryById(id: Long): ChatHistory?

    @Insert
    suspend fun insert(history: ChatHistory): Long

    @Update
    suspend fun update(history: ChatHistory)

    @Delete
    suspend fun delete(history: ChatHistory)

    @Query("DELETE FROM chat_histories WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("SELECT COUNT(*) FROM chat_histories")
    suspend fun getCount(): Int
}