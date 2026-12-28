package com.sergiocunduri.fastplayer.feature.live.presentation.epg

import com.sergiocunduri.fastplayer.domain.model.Category
import com.sergiocunduri.fastplayer.domain.model.Channel
import com.sergiocunduri.fastplayer.domain.util.AdultContentVisibilityPolicy

fun isLiveGuideCategoryLocked(category: Category, parentalControlLevel: Int): Boolean =
    parentalControlLevel in 1..2 && (category.isAdult || category.isUserProtected)

fun isLiveGuideCategoryAccessible(
    category: Category,
    parentalControlLevel: Int,
    unlockedCategoryIds: Set<Long>
): Boolean {
    if (!category.isAdult && !category.isUserProtected) {
        return true
    }
    return AdultContentVisibilityPolicy.showInAggregatedSurfaces(parentalControlLevel) ||
        category.id in unlockedCategoryIds
}

fun isLiveGuideChannelLocked(
    channel: Channel,
    categoriesById: Map<Long, Category>,
    parentalControlLevel: Int
): Boolean {
    if (parentalControlLevel !in 1..2) {
        return false
    }
    val categoryLocked = channel.categoryId
        ?.let(categoriesById::get)
        ?.let { category -> category.isAdult || category.isUserProtected }
        ?: false
    return channel.isAdult || channel.isUserProtected || categoryLocked
}
