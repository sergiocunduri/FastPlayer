package com.sergiocunduri.fastplayer.feature.settings.presentation

import android.content.Context
import com.sergiocunduri.fastplayer.domain.policy.applyLiveCategorySections
import com.sergiocunduri.fastplayer.domain.policy.applyProviderCategoryDisplayPreferences
import com.sergiocunduri.fastplayer.domain.settings.SettingsPreferences
import com.sergiocunduri.fastplayer.domain.model.ActiveLiveSource
import com.sergiocunduri.fastplayer.domain.model.Category
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.VirtualCategoryIds
import com.sergiocunduri.fastplayer.domain.repository.ChannelRepository
import com.sergiocunduri.fastplayer.domain.repository.CombinedM3uRepository
import com.sergiocunduri.fastplayer.domain.usecase.GetCustomCategories
import com.sergiocunduri.fastplayer.feature.settings.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
fun observeGuideDefaultCategoryOptions(
    combinedM3uRepository: CombinedM3uRepository,
    channelRepository: ChannelRepository,
    preferencesRepository: SettingsPreferences,
    getCustomCategories: GetCustomCategories,
    appContext: Context
): Flow<List<Category>> {
    val allChannelsName = appContext.getString(R.string.settings_guide_default_category_fallback)
    val favoritesName = appContext.getString(R.string.settings_guide_default_category_favorites)
    return combinedM3uRepository.getActiveLiveSource().flatMapLatest { activeSource ->
        when (activeSource) {
            is ActiveLiveSource.CombinedM3uSource -> {
                combine(
                    combinedM3uRepository.getCombinedCategories(activeSource.profileId),
                    flow {
                        emit(combinedM3uRepository.getProfile(activeSource.profileId)?.members.orEmpty())
                    }.flatMapLatest { members ->
                        getCustomCategories(
                            members.filter { it.enabled }.map { it.providerId },
                            ContentType.LIVE
                        )
                    }
                ) { combinedCategories, customCategories ->
                    buildGuideDefaultCategoryOptions(
                        physicalCategories = combinedCategories.map { it.category },
                        customCategories = customCategories,
                        allChannelsName = allChannelsName
                    )
                }
            }

            is ActiveLiveSource.ProviderSource -> {
                combine(
                    channelRepository.getCategories(activeSource.providerId),
                    getCustomCategories(activeSource.providerId, ContentType.LIVE),
                    preferencesRepository.getHiddenCategoryIds(activeSource.providerId, ContentType.LIVE),
                    preferencesRepository.getLiveCategoryOrder(activeSource.providerId)
                ) { categories, customCategories, hiddenCategoryIds, categoryOrder ->
                    val visibleProviderCategories = applyProviderCategoryDisplayPreferences(
                        categories = categories.filter { it.id != ChannelRepository.ALL_CHANNELS_ID },
                        hiddenCategoryIds = hiddenCategoryIds,
                        sortMode = categoryOrder.sortMode,
                        manualCategoryIds = categoryOrder.normalIds
                    )
                    applyLiveCategorySections(buildGuideDefaultCategoryOptions(
                        physicalCategories = visibleProviderCategories,
                        customCategories = customCategories,
                        allChannelsName = allChannelsName
                    ), categoryOrder.pinnedCategoryIds, categoryOrder)
                }
            }

            null -> flowOf(
                listOf(
                    Category(
                        id = VirtualCategoryIds.FAVORITES,
                        name = favoritesName,
                        type = ContentType.LIVE,
                        isVirtual = true
                    ),
                    Category(
                        id = ChannelRepository.ALL_CHANNELS_ID,
                        name = allChannelsName,
                        type = ContentType.LIVE
                    )
                )
            )
        }
    }
}

fun buildGuideDefaultCategoryOptions(
    physicalCategories: List<Category>,
    customCategories: List<Category>,
    allChannelsName: String
): List<Category> {
    val favorites = customCategories.find { it.id == VirtualCategoryIds.FAVORITES }
    return buildList {
        if (favorites != null) {
            add(favorites)
        }
        addAll(customCategories.filter { it.id != VirtualCategoryIds.FAVORITES })
        add(
            Category(
                id = ChannelRepository.ALL_CHANNELS_ID,
                name = allChannelsName,
                type = ContentType.LIVE,
                count = physicalCategories.sumOf(Category::count)
            )
        )
        addAll(physicalCategories)
    }
}
