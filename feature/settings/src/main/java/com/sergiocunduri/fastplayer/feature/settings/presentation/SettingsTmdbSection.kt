package com.sergiocunduri.fastplayer.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergiocunduri.fastplayer.core.ui.components.PhoneAddQrPanel
import com.sergiocunduri.fastplayer.domain.phone.PhoneAddKind
import com.sergiocunduri.fastplayer.feature.settings.R

public fun LazyListScope.settingsTmdbSection(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    firstFocusModifier: Modifier = Modifier,
    targetItemId: String? = null,
    targetFocusModifier: Modifier = Modifier,
) {
    item {
        var showTmdbKeyDialog by rememberSaveable { mutableStateOf(false) }
        var showTmdbLanguageDialog by rememberSaveable { mutableStateOf(false) }
        val isConfigured = uiState.tmdbCustomApiKey.isNotBlank()
        val maskedStatus = if (isConfigured) {
            stringResource(R.string.settings_tmdb_custom_api_key_configured) + " (••••)"
        } else {
            stringResource(R.string.settings_tmdb_custom_api_key_default)
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SettingsRow(
                label = stringResource(R.string.settings_tmdb_page_title),
                value = stringResource(R.string.settings_tmdb_instructions),
            )
            ClickableSettingsRow(
                label = stringResource(R.string.settings_tmdb_custom_api_key),
                value = maskedStatus,
                onClick = {
                    viewModel.clearTmdbConnectionStatus()
                    showTmdbKeyDialog = true
                },
                modifier = if (targetItemId == "tmdb.api_key") targetFocusModifier else firstFocusModifier,
            )
            ClickableSettingsRow(
                label = stringResource(R.string.settings_tmdb_test_connection),
                value = if (uiState.tmdbConnectionStatus == TmdbConnectionStatus.IDLE) {
                    ""
                } else {
                    stringResource(uiState.tmdbConnectionStatus.labelResId())
                },
                enabled = uiState.tmdbConnectionStatus != TmdbConnectionStatus.TESTING,
                onClick = { viewModel.testTmdbConnection() },
                modifier = if (targetItemId == "tmdb.test_connection") targetFocusModifier else Modifier,
            )
            if (isConfigured) {
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_tmdb_clear),
                    value = "",
                    onClick = { viewModel.setTmdbCustomApiKey("") },
                    modifier = if (targetItemId == "tmdb.clear") targetFocusModifier else Modifier,
                )
            }
            ClickableSettingsRow(
                label = stringResource(R.string.settings_tmdb_language),
                value = uiState.tmdbLanguage,
                onClick = { showTmdbLanguageDialog = true },
                modifier = if (targetItemId == "tmdb.language") targetFocusModifier else Modifier,
            )
        }

        if (showTmdbKeyDialog) {
            TmdbCustomApiKeyDialog(
                initialValue = uiState.tmdbCustomApiKey,
                connectionStatus = uiState.tmdbConnectionStatus,
                onTestConnection = { candidateKey ->
                    viewModel.testTmdbConnection(candidateKey)
                },
                onDismiss = {
                    viewModel.clearTmdbConnectionStatus()
                    showTmdbKeyDialog = false
                },
                onSave = { newKey ->
                    viewModel.setTmdbCustomApiKey(newKey)
                    showTmdbKeyDialog = false
                },
            )
        }

        if (showTmdbLanguageDialog) {
            TmdbLanguageDialog(
                selectedLanguage = uiState.tmdbLanguage,
                onDismiss = { showTmdbLanguageDialog = false },
                onSelect = { language ->
                    viewModel.setTmdbLanguage(language)
                    showTmdbLanguageDialog = false
                },
            )
        }
    }

    item {
        val phoneState by viewModel.phoneAddState.collectAsStateWithLifecycle()
        PhoneAddQrPanel(
            url = phoneState.url.takeIf { phoneState.kind == PhoneAddKind.TMDB },
            title = stringResource(R.string.settings_tmdb_phone_qr_title),
            description = stringResource(R.string.settings_tmdb_phone_qr_description),
            status = when {
                phoneState.kind != PhoneAddKind.TMDB -> null
                phoneState.completed -> stringResource(R.string.settings_tmdb_phone_qr_complete)
                phoneState.error -> stringResource(R.string.settings_epg_phone_qr_error)
                phoneState.url == null && !phoneState.busy -> stringResource(R.string.settings_epg_phone_qr_expired)
                else -> null
            },
            startLabel = stringResource(R.string.settings_epg_phone_qr_start),
            stopLabel = stringResource(R.string.settings_epg_phone_qr_stop),
            onStart = viewModel::startTmdbPhoneAdd,
            onStop = viewModel::stopTmdbPhoneAdd,
        )
    }
}
