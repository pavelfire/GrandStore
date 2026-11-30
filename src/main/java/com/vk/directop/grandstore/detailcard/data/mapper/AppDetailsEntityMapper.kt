package com.vk.directop.grandstore.detailcard.data.mapper

import com.vk.directop.grandstore.detailcard.data.local.AppDetailsEntity
import com.vk.directop.grandstore.detailcard.domain.model.AppDetails
import javax.inject.Inject

class AppDetailsEntityMapper @Inject constructor() {
    fun toDomain(entity: AppDetailsEntity): AppDetails = AppDetails(
        id = entity.id,
        name = entity.name,
        developer = entity.developer,
        category = entity.category,
        ageRating = entity.ageRating,
        size = entity.size,
        iconUrl = entity.iconUrl,
        screenshotUrls = entity.screenshotUrls,
        description = entity.description,
        isInWishlist = entity.isInWishlist,
    )

    fun toEntity(details: AppDetails): AppDetailsEntity = AppDetailsEntity(
        id = details.id,
        name = details.name,
        developer = details.developer,
        category = details.category,
        ageRating = details.ageRating,
        size = details.size,
        iconUrl = details.iconUrl,
        screenshotUrls = details.screenshotUrls,
        description = details.description,
        isInWishlist = details.isInWishlist,
    )
}
