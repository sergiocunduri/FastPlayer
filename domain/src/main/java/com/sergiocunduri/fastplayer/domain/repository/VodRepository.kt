package com.sergiocunduri.fastplayer.domain.repository

import com.sergiocunduri.fastplayer.domain.model.Category
import com.sergiocunduri.fastplayer.domain.model.VodCatalogItem
import com.sergiocunduri.fastplayer.domain.model.VodCategoryHydration
import com.sergiocunduri.fastplayer.domain.model.VodCategoryHydrationRequest
import com.sergiocunduri.fastplayer.domain.model.VodSearchResult
import com.sergiocunduri.fastplayer.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface VodRepository {
    fun getCategories(providerId: Long): Flow<List<Category>>
    fun getCategoryPreview(providerId: Long, categoryId: Long, limit: Int): Flow<List<VodCatalogItem>>
    fun getCategoryItems(providerId: Long, categoryId: Long): Flow<List<VodCatalogItem>>
    fun observeHydration(providerId: Long, categoryId: Long): Flow<VodCategoryHydration?>
    suspend fun ensurePreview(providerId: Long, categoryId: Long): Result<Unit>
    suspend fun requestCategoryHydration(providerId: Long, categoryId: Long, request: VodCategoryHydrationRequest): Result<Unit>
    suspend fun hydrateCompletely(providerId: Long, categoryId: Long): Result<Unit>
    suspend fun searchVod(providerId: Long, query: String, page: Int): Result<VodSearchResult>
}
