package com.sergiocunduri.fastplayer.feature.settings.presentation

import com.google.common.truth.Truth.assertThat
import com.sergiocunduri.fastplayer.domain.settings.SettingsPreferences
import com.sergiocunduri.fastplayer.domain.settings.SettingsOperations
import com.sergiocunduri.fastplayer.domain.model.ActiveLiveSource
import com.sergiocunduri.fastplayer.domain.model.LegacyProvider as Provider
import com.sergiocunduri.fastplayer.domain.model.ProviderType
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.sync.ProviderSectionSyncResult
import com.sergiocunduri.fastplayer.domain.repository.CombinedM3uRepository
import com.sergiocunduri.fastplayer.domain.repository.ProviderRepository
import com.sergiocunduri.fastplayer.domain.repository.SyncMetadataRepository
import com.sergiocunduri.fastplayer.domain.usecase.SyncProvider
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsSurfaceRefreshPort
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsProviderActionsTest {

    private val providerRepository: ProviderRepository = mock()
    private val combinedM3uRepository: CombinedM3uRepository = mock()
    private val preferencesRepository: SettingsPreferences = mock()
    private val syncProvider: SyncProvider = mock()
    private val settingsOperations: SettingsOperations = mock()
    private val syncMetadataRepository: SyncMetadataRepository = mock()
    private val surfaceRefreshPort: SettingsSurfaceRefreshPort = mock()
    private val uiState = MutableStateFlow(SettingsUiState())
    private val requestedSyncs = mutableListOf<Long>()

    private val actions = SettingsProviderActions(
        appContext = mock<android.content.Context>(defaultAnswer = org.mockito.stubbing.Answer { call ->
            if (call.method.name == "getString") "res:${call.arguments[0]}" else org.mockito.Answers.RETURNS_DEFAULTS.answer(call)
        }),
        providerRepository = providerRepository,
        combinedM3uRepository = combinedM3uRepository,
        preferencesRepository = preferencesRepository,
        syncProvider = syncProvider,
        settingsOperations = settingsOperations,
        syncMetadataRepository = syncMetadataRepository,
        surfaceRefreshPort = surfaceRefreshPort,
        uiState = uiState,
        onSyncRequested = { _, provider -> requestedSyncs += provider.id }
    )

    @Test fun rebuildRemainsVisibleUntilBothDurableSectionsComplete() = runTest {
        whenever(providerRepository.getProvider(7L)).thenReturn(Provider(
            id = 7L, name = "Xtream", type = ProviderType.XTREAM_CODES, serverUrl = "https://example.test"
        ))
        whenever(preferencesRepository.getXtreamTextImportGeneration()).thenReturn(0L)
        whenever(preferencesRepository.getXtreamTextImportAppliedGeneration(7L)).thenReturn(0L)
        whenever(settingsOperations.rebuildXtreamIndex(eq(7L), any())).thenReturn(
            Result.success(ProviderSectionSyncResult(queued = true))
        )
        val jobs = MutableStateFlow(listOf(
            com.sergiocunduri.fastplayer.domain.settings.SettingsXtreamIndexJob(7L, "MOVIE", "QUEUED", 0, null),
            com.sergiocunduri.fastplayer.domain.settings.SettingsXtreamIndexJob(7L, "SERIES", "QUEUED", 0, null)
        ))
        whenever(settingsOperations.observeXtreamIndexJobs()).thenReturn(jobs)
        actions.rebuildProviderIndex(this, 7L).start()
        runCurrent()
        assertThat(uiState.value.isSyncing).isTrue()
        jobs.value = jobs.value.map { it.copy(state = "SUCCESS", indexedRows = 20) }
        advanceUntilIdle()
        assertThat(uiState.value.isSyncing).isFalse()
    }

    @Test
    fun successfulManualLiveRefreshPreventsRepeatedSyncOnProviderSwitch() = runTest {
        whenever(providerRepository.getProvider(7L)).thenReturn(Provider(
            id = 7L, name = "Portal", type = ProviderType.STALKER_PORTAL, serverUrl = "https://example.com"
        ))
        whenever(syncMetadataRepository.getMetadata(7L)).thenReturn(com.sergiocunduri.fastplayer.domain.model.SyncMetadata(
            providerId = 7L, lastLiveSuccess = System.currentTimeMillis()
        ))
        actions.setActiveProvider(this, 7L)
        advanceUntilIdle()
        assertThat(requestedSyncs).isEmpty()
    }

    @Test
    fun staleProviderActivationRequestsPolicyAwareAutomaticCheck() = runTest {
        whenever(providerRepository.getProvider(7L)).thenReturn(Provider(
            id = 7L, name = "Portal", type = ProviderType.STALKER_PORTAL, serverUrl = "https://example.com"
        ))
        actions.setActiveProvider(this, 7L)
        advanceUntilIdle()
        assertThat(requestedSyncs).isEmpty()
        verify(settingsOperations).requestAutomaticSyncCheck()
    }

    @Test
    fun changedTextDecodingRebuildsXtreamIndexBeforeOrdinaryRefresh() = runTest {
        whenever(providerRepository.getProvider(7L)).thenReturn(Provider(
            id = 7L, name = "Xtream", type = ProviderType.XTREAM_CODES, serverUrl = "https://example.com"
        ))
        whenever(preferencesRepository.getXtreamTextImportGeneration()).thenReturn(2L)
        whenever(preferencesRepository.getXtreamTextImportAppliedGeneration(7L)).thenReturn(1L)
        val receipt = ProviderSectionSyncResult(queued = true)
        whenever(settingsOperations.rebuildXtreamIndex(eq(7L), any())).thenReturn(Result.success(receipt))

        assertThat(actions.prepareProviderRefresh(7L)).isEqualTo(Result.success(receipt))
        verify(preferencesRepository).markXtreamTextImportApplied(7L, 2L)
    }

    @Test
    fun incompleteTextDecodingRebuildRemainsPendingAndPreservesWarnings() = runTest {
        whenever(providerRepository.getProvider(7L)).thenReturn(Provider(
            id = 7L, name = "Xtream", type = ProviderType.XTREAM_CODES, serverUrl = "https://example.com"
        ))
        whenever(preferencesRepository.getXtreamTextImportGeneration()).thenReturn(2L)
        whenever(preferencesRepository.getXtreamTextImportAppliedGeneration(7L)).thenReturn(1L)
        val receipt = ProviderSectionSyncResult(queued = true, partial = true, warnings = listOf("Movies unavailable"))
        whenever(settingsOperations.rebuildXtreamIndex(eq(7L), any())).thenReturn(Result.success(receipt))

        assertThat(actions.prepareProviderRefresh(7L)).isEqualTo(Result.success(receipt))
        verify(preferencesRepository, never()).markXtreamTextImportApplied(any(), any())
    }

    @Test
    fun providerWithFutureSyncTimestampIsStaleAfterBackwardClockJump() {
        assertThat(
            shouldAutoSyncProvider(
                lastSyncedAt = 10_001L,
                now = 10_000L,
                staleAfterMillis = 86_400_000L
            )
        ).isTrue()
    }

    @Test
    fun setActiveProvider_refreshesProviderScopedTvSurfaces() = runTest(StandardTestDispatcher()) {
        val provider = Provider(
            id = 7L,
            name = "Provider Seven",
            type = ProviderType.M3U,
            serverUrl = "https://example.com",
            lastSyncedAt = System.currentTimeMillis()
        )
        whenever(providerRepository.getProvider(7L)).thenReturn(provider)

        actions.setActiveProvider(this, 7L)
        advanceUntilIdle()

        verify(preferencesRepository).setLastActiveProviderId(7L)
        verify(combinedM3uRepository).setActiveLiveSource(ActiveLiveSource.ProviderSource(7L))
        verify(providerRepository).setActiveProvider(7L)
        verify(surfaceRefreshPort).refreshWatchNext()
        verify(surfaceRefreshPort).refreshRecommendations()
        verify(surfaceRefreshPort).refreshTvInputCatalog()
        verify(syncProvider, never()).invoke(any(), any())
    }

    @Test
    fun deleteProvider_refreshesProviderScopedTvSurfaces() = runTest(StandardTestDispatcher()) {
        whenever(providerRepository.deleteProvider(eq(7L), any())).thenReturn(
            Result.success(
                com.sergiocunduri.fastplayer.domain.repository.ProviderDeleteOutcome(
                    providerId = 7L,
                    pendingCleanupActions = 0,
                    reconciliationRequested = true
                )
            )
        )

        actions.deleteProvider(this, 7L)
        advanceUntilIdle()

        verify(providerRepository).deleteProvider(eq(7L), any())
        verify(surfaceRefreshPort).refreshWatchNext()
        verify(surfaceRefreshPort).refreshRecommendations()
        verify(surfaceRefreshPort).refreshTvInputCatalog()
        assertThat(uiState.value.userMessage).isEqualTo("res:${com.sergiocunduri.fastplayer.feature.settings.R.string.settings_msg_provider_deleted}")
    }

    @Test
    fun deleteProvider_surfacesLibraryDeletedWhileCleanupIsPending() = runTest(StandardTestDispatcher()) {
        whenever(providerRepository.deleteProvider(eq(7L), any())).thenReturn(
            Result.success(
                com.sergiocunduri.fastplayer.domain.repository.ProviderDeleteOutcome(
                    providerId = 7L,
                    pendingCleanupActions = 3,
                    reconciliationRequested = true
                )
            )
        )

        actions.deleteProvider(this, 7L)
        advanceUntilIdle()

        assertThat(uiState.value.userMessage)
            .isEqualTo("res:${com.sergiocunduri.fastplayer.feature.settings.R.string.settings_msg_provider_library_deleted_cleanup}")
    }

    @Test
    fun deleteProvider_stillCompletesSuccessWhenFollowUpRefreshFails() = runTest(StandardTestDispatcher()) {
        whenever(providerRepository.deleteProvider(eq(7L), any())).thenReturn(
            Result.success(
                com.sergiocunduri.fastplayer.domain.repository.ProviderDeleteOutcome(
                    providerId = 7L,
                    pendingCleanupActions = 0,
                    reconciliationRequested = true
                )
            )
        )
        doThrow(IllegalStateException("refresh boom")).whenever(surfaceRefreshPort)
            .refreshRecommendations()
        var onSuccessCalled = false

        actions.deleteProvider(this, 7L, onSuccess = { onSuccessCalled = true })
        advanceUntilIdle()

        verify(providerRepository).deleteProvider(eq(7L), any())
        verify(surfaceRefreshPort).refreshWatchNext()
        verify(surfaceRefreshPort).refreshRecommendations()
        verify(surfaceRefreshPort).refreshTvInputCatalog()
        assertThat(onSuccessCalled).isTrue()
        assertThat(uiState.value.isDeletingProvider).isFalse()
        assertThat(uiState.value.userMessage).isEqualTo("res:${com.sergiocunduri.fastplayer.feature.settings.R.string.settings_msg_provider_deleted}")
    }
}
