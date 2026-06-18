package com.example.data

import kotlinx.coroutines.flow.Flow

class TransitRepository(private val transitDao: TransitDao) {

    // Routes
    val allRoutesFlow: Flow<List<BusRoute>> = transitDao.getAllRoutesFlow()

    suspend fun getAllRoutes(): List<BusRoute> = transitDao.getAllRoutes()

    suspend fun insertRoute(route: BusRoute) = transitDao.insertRoute(route)

    suspend fun updateRoute(route: BusRoute) = transitDao.updateRoute(route)

    suspend fun deleteRoute(route: BusRoute) = transitDao.deleteRoute(route)

    // Chat History
    val chatHistoryFlow: Flow<List<ChatHistory>> = transitDao.getChatHistoryFlow()

    suspend fun insertChat(chat: ChatHistory) = transitDao.insertChat(chat)

    suspend fun clearChatHistory() = transitDao.clearChatHistory()
}
