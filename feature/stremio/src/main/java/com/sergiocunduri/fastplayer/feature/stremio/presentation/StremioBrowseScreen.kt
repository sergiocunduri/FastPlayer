package com.sergiocunduri.fastplayer.feature.stremio.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.core.ui.components.dialogs.PremiumDialog
import com.sergiocunduri.fastplayer.core.ui.components.dialogs.PremiumDialogFooterButton
import com.sergiocunduri.fastplayer.core.ui.interaction.TvButton
import com.sergiocunduri.fastplayer.feature.stremio.R
import com.sergiocunduri.fastplayer.feature.stremio.api.StremioScaffoldContent
import com.sergiocunduri.fastplayer.domain.model.stremio.StremioPlaybackHistory
import com.sergiocunduri.fastplayer.domain.model.stremio.StremioMetaPreview
import com.sergiocunduri.fastplayer.domain.model.stremio.installFingerprint

@Composable
internal fun StremioBrowseScreen(
    scaffold: StremioScaffoldContent,
    showContinueWatching: Boolean,
    addonsViewModel: AddonsViewModel,
    browseViewModel: StremioCatalogBrowseViewModel,
    onManageAddons: () -> Unit,
    onOpenItem: (Long, StremioMetaPreview) -> Unit,
    onOpenHistory: (StremioPlaybackHistory, Long) -> Unit
) {
    val addonsState = addonsViewModel.state.collectAsStateWithLifecycle().value
    var showContinueWatchingDialog by rememberSaveable { mutableStateOf(false) }
    if (showContinueWatchingDialog) {
        StremioViewingContent(onBack = { showContinueWatchingDialog = false }, onOpen = { addonId, history -> onOpenHistory(history, addonId) }, onDetails = onOpenItem)
        return
    }
    scaffold(
        AppDestination.Addons,
        stringResource(R.string.stremio_browse_title),
        null,
        true,
        false,
        false
    ) {
        StremioCatalogBrowseContent(
            viewModel = browseViewModel,
            onOpenItem = onOpenItem,
            onManageAddons = onManageAddons,
            onContinueWatching = if (showContinueWatching) {
                { showContinueWatchingDialog = true }
            } else null
        )
    }

}
