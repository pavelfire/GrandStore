package com.vk.directop.grandstore.detailcard.data.repository

import com.vk.directop.grandstore.data.remote.CatalogApi
import com.vk.directop.grandstore.detailcard.data.local.AppDetailsDao
import com.vk.directop.grandstore.detailcard.data.mapper.AppDetailsEntityMapper
import com.vk.directop.grandstore.detailcard.data.mapper.AppDetailsMapper
import com.vk.directop.grandstore.detailcard.data.mapper.GameMapper
import com.vk.directop.grandstore.detailcard.data.source.HardcodedGamesDataSource
import com.vk.directop.grandstore.detailcard.domain.model.AppDetails
import com.vk.directop.grandstore.detailcard.domain.model.Game
import com.vk.directop.grandstore.detailcard.domain.repository.GamesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class GamesRepositoryImpl @Inject constructor(
    private val dataSource: HardcodedGamesDataSource,
    private val mapper: GameMapper,
    private val api: CatalogApi,
    private val appDetailsMapper: AppDetailsMapper,
    private val appDetailsDao: AppDetailsDao,
    private val entityMapper: AppDetailsEntityMapper,
) : GamesRepository {

    override suspend fun getAppDetails(id: String): AppDetails {
        val remote = appDetailsMapper.toDomain(api.getApp(id))
        val saved = appDetailsDao.getAppDetails(id).first()
        val details = remote.copy(isInWishlist = saved?.isInWishlist ?: false)
        appDetailsDao.insert(entityMapper.toEntity(details))
        return details
    }

    override fun observeAppDetails(id: String): Flow<AppDetails> {
        return appDetailsDao.getAppDetails(id)
            .filterNotNull()
            .map { entityMapper.toDomain(it) }
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        currentEntity?.let {
            appDetailsDao.updateWishlistStatus(id, !it.isInWishlist)
        }
    }

    override fun getGameById(id: String): Game? =
        games().find { it.id == id }

    override fun getShowcasePages(): List<List<Game>> =
        games()
            .take(SHOWCASE_PAGE_SIZE * SHOWCASE_PAGE_COUNT)
            .chunked(SHOWCASE_PAGE_SIZE)

    private fun games(): List<Game> =
        dataSource.getGames().map(mapper::toDomain)

    private companion object {
        const val SHOWCASE_PAGE_SIZE = 3
        const val SHOWCASE_PAGE_COUNT = 3
    }
}
