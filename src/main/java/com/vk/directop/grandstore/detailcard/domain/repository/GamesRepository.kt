package com.vk.directop.grandstore.detailcard.domain.repository

import com.vk.directop.grandstore.detailcard.domain.model.AppDetails
import com.vk.directop.grandstore.detailcard.domain.model.Game
import kotlinx.coroutines.flow.Flow

interface GamesRepository {
    fun getGameById(id: String): Game?
    fun getShowcasePages(): List<List<Game>>
    suspend fun getAppDetails(id: String): AppDetails
    fun observeAppDetails(id: String): Flow<AppDetails>
    suspend fun toggleWishlist(id: String)
}
