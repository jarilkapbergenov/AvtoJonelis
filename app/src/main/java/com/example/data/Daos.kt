package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransitDao {
    // Bus Routes operations
    @Query("SELECT * FROM bus_routes ORDER BY number ASC")
    fun getAllRoutesFlow(): Flow<List<BusRoute>>

    @Query("SELECT * FROM bus_routes ORDER BY number ASC")
    suspend fun getAllRoutes(): List<BusRoute>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: BusRoute)

    @Update
    suspend fun updateRoute(route: BusRoute)

    @Delete
    suspend fun deleteRoute(route: BusRoute)

    // Chat History operations
    @Query("SELECT * FROM chat_history ORDER BY timestamp ASC")
    fun getChatHistoryFlow(): Flow<List<ChatHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatHistory)

    @Query("DELETE FROM chat_history")
    suspend fun clearChatHistory()
}
