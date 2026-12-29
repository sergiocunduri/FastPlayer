package com.sergiocunduri.fastplayer.app

import com.sergiocunduri.fastplayer.domain.model.AppTextSize
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Build
import android.os.StrictMode
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.view.doOnPreDraw
import com.sergiocunduri.fastplayer.app.cast.CastRouteChooserActivity
import com.sergiocunduri.fastplayer.app.device.isTelevisionDevice
import com.sergiocunduri.fastplayer.core.ui.localization.resolveAppLocale
import com.sergiocunduri.fastplayer.app.navigation.AppNavigation
import com.sergiocunduri.fastplayer.app.navigation.AppNavigationCoordinator
import com.sergiocunduri.fastplayer.app.navigation.ExternalNavigationRequestParser
import com.sergiocunduri.fastplayer.app.navigation.shouldHandleLaunchIntent
import com.sergiocunduri.fastplayer.core.navigation.PlayerNavigationRequest
import com.sergiocunduri.fastplayer.core.navigation.ExternalNavigationRequest
import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.feature.playback.cast.CastManager
import com.sergiocunduri.fastplayer.core.ui.theme.FastPlayerTheme
import com.sergiocunduri.fastplayer.app.ui.time.LocalAppTimeFormat
import com.sergiocunduri.fastplayer.app.ui.time.toUiTimeFormat
import com.sergiocunduri.fastplayer.feature.live.presentation.time.LocalLiveTimeFormat
import com.sergiocunduri.fastplayer.core.ui.time.LocalUiTimeFormat
import com.sergiocunduri.fastplayer.domain.repository.ProviderRepository
import com.sergiocunduri.fastplayer.domain.model.AppTheme
import dagger.hilt.android.AndroidEntryPoint

import javax.inject.Inject
import com.sergiocunduri.fastplayer.data.preferences.PreferencesRepository
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import com.sergiocunduri.fastplayer.core.ui.design.AppColors
import com.sergiocunduri.fastplayer.core.ui.design.BrowseVisualStyle
import com.sergiocunduri.fastplayer.core.ui.design.LocalAppSpacing
import com.sergiocunduri.fastplayer.core.ui.interaction.TvPrimaryButton
import com.sergiocunduri.fastplayer.core.ui.interaction.TvSecondaryButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.LayoutDirection
import android.content.res.Configuration
import android.text.TextUtils
import android.view.View
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Resources
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.sergiocunduri.fastplayer.app.diagnostics.CrashReportStore
import com.sergiocunduri.fastplayer.app.backup.BackupFileBridge
import com.sergiocunduri.fastplayer.app.navigation.playerNavigationRequest
import com.sergiocunduri.fastplayer.app.settings.AppSettingsBackupFileAdapter
import com.sergiocunduri.fastplayer.app.settings.AppSettingsPlatformHost
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsPlatformHost
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsRecordingPlaybackRequest
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogPlatformHost
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogUpdateAction
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogUpdateNotice
import com.sergiocunduri.fastplayer.app.catalog.AppCatalogUpdatePort
import com.sergiocunduri.fastplayer.app.update.AppUpdateInstaller
import com.sergiocunduri.fastplayer.app.update.GitHubReleaseChecker
import com.sergiocunduri.fastplayer.app.update.GitHubReleaseInfo
import com.sergiocunduri.fastplayer.domain.config.FastPlayerPolicy
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@AndroidEntryPoint
class MainActivity : ComponentActivity(), CatalogPlatformHost {

    companion object {
        const val EXTRA_PLAYER_REQUEST = "com.sergiocunduri.fastplayer.app.extra.PLAYER_REQUEST"
        const val EXTRA_EXTERNAL_DESTINATION = "com.sergiocunduri.fastplayer.app.extra.EXTERNAL_DESTINATION"
        const val EXTRA_EXTERNAL_ROUTE = "com.sergiocunduri.fastplayer.app.extra.EXTERNAL_ROUTE"
        private const val MAX_PIP_ASPECT_RATIO = 2.39f
        private const val MIN_PIP_ASPECT_RATIO = 1f / MAX_PIP_ASPECT_RATIO
    }

    private data class PlayerPictureInPictureState(
        val enabled: Boolean = false,
        val isPlaying: Boolean = false,
        val aspectRatio: Rational? = null
    )

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    @Inject
    lateinit var providerRepository: ProviderRepository

    @Inject
    internal lateinit var appStartupCoordinator: AppStartupCoordinator

    @Inject
    lateinit var castManager: CastManager

    @Inject
    lateinit var databaseStartupCoordinator: DatabaseStartupCoordinator

    @Inject
    lateinit var appVisibleBackgroundWork: com.sergiocunduri.fastplayer.app.service.AppVisibleBackgroundWork

    @Inject
    lateinit var gitHubReleaseChecker: GitHubReleaseChecker

    @Inject
    lateinit var appUpdateInstaller: AppUpdateInstaller

    @Inject
    lateinit var appCatalogUpdatePort: AppCatalogUpdatePort

    private val _pictureInPictureModeFlow = MutableStateFlow(false)
    val pictureInPictureModeFlow: StateFlow<Boolean> = _pictureInPictureModeFlow.asStateFlow()

    private val appNavigationCoordinator: AppNavigationCoordinator by viewModels()

    private val pendingExternalNavigationRequests = ArrayDeque<ExternalNavigationRequest>()

    @Inject
    lateinit var externalNavigationRequestParser: ExternalNavigationRequestParser

    @Inject
    lateinit var settingsBackupFileAdapter: AppSettingsBackupFileAdapter

    private val settingsPlatformHost: SettingsPlatformHost by lazy {
        AppSettingsPlatformHost(
            context = this,
            backupFiles = settingsBackupFileAdapter,
            playRecordingOperation = { request: SettingsRecordingPlaybackRequest ->
                openPlayer(
                    playerNavigationRequest(
                        streamUrl = request.streamUrl,
                        title = request.title,
                        internalId = request.internalId ?: -1L,
                        providerId = request.providerId,
                        contentType = request.contentType ?: "MOVIE",
                        returnDestination = AppDestination.Settings()
                    )
                )
            },
            shareBackupOperation = { uri ->
                runCatching {
                    startActivity(BackupFileBridge.buildShareIntent(uri))
                    Result.success(Unit)
                }.getOrElse { error ->
                    Result.error(getString(R.string.settings_backup_share_failed), error)
                }
            },
            shareCrashReportOperation = {
                val file = CrashReportStore.latestReportFile(this)
                if (!file.isFile || file.length() <= 0L) {
                    Result.error(getString(R.string.settings_crash_report_missing))
                } else {
                    runCatching {
                        val uri = CrashReportStore.providerUriForFile(this, file)
                        startActivity(CrashReportStore.buildShareIntent(uri))
                        Result.success(Unit)
                    }.getOrElse { error ->
                        Result.error(getString(R.string.settings_crash_report_share_failed), error)
                    }
                }
            }
        )
    }

    private var playerPictureInPictureState = PlayerPictureInPictureState()

    override fun onCreate(savedInstanceState: Bundle?) {
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build()
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build()
            )
        }
        super.onCreate(savedInstanceState)
        // Disable legacy window-fitting so Compose receives IME insets directly.
        // This fixes keyboard-covers-input-field on API 30+ where adjustResize is
        // ignored when the theme sets windowFullscreen=true.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        applyImmersiveSystemUi()
        _pictureInPictureModeFlow.value = isInPictureInPictureMode
        if (shouldHandleLaunchIntent(savedInstanceState != null, intent?.flags ?: 0)) {
            handleExternalIntent(intent)
        }
        if (isTelevisionDevice()) {
            // Lock TVs to landscape — the manifest uses "unspecified" so phones/tablets
            // can freely rotate, but TV UI is designed for landscape only.
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        setContent {
            val appLanguage by preferencesRepository.appLanguage.collectAsState(initial = "system")
            val appTimeFormat by preferencesRepository.appTimeFormat.collectAsState(initial = com.sergiocunduri.fastplayer.domain.model.AppTimeFormat.SYSTEM)
            val appTheme by preferencesRepository.appTheme.collectAsState(initial = AppTheme.DEFAULT)
            val databaseStartupState by databaseStartupCoordinator.state.collectAsState()
            val currentContext = LocalContext.current
            
            val appTextSize by preferencesRepository.appTextSize.collectAsState(
                initial = AppTextSize()
            )
            val systemDensity = androidx.compose.ui.platform.LocalDensity.current
            val textDensity = remember(systemDensity, appTextSize) {
                androidx.compose.ui.unit.Density(
                    systemDensity.density,
                    appTextSize.resolvedScale(systemDensity.fontScale)
                )
            }
            val deviceConfiguration = LocalConfiguration.current
            val configuration = remember(appLanguage, deviceConfiguration, appTextSize, systemDensity) {
                val locale = resolveAppLocale(
                    preferredLanguageTag = appLanguage,
                    baseConfiguration = deviceConfiguration
                )
                val conf = Configuration(deviceConfiguration)
                conf.fontScale = appTextSize.resolvedScale(systemDensity.fontScale)
                conf.setLocale(locale)
                conf.setLayoutDirection(locale)
                conf
            }
            val localizedContext = remember(configuration, currentContext) {
                val configurationContext = currentContext.createConfigurationContext(configuration)
                object : ContextWrapper(currentContext) {
                    override fun getResources(): Resources = configurationContext.resources
                    override fun getAssets(): AssetManager = configurationContext.assets
                    override fun getSystemService(name: String): Any? {
                        return if (name == Context.LAYOUT_INFLATER_SERVICE) {
                            configurationContext.getSystemService(name)
                        } else {
                            super.getSystemService(name)
                        }
                    }
                }
            }

            val layoutDirection = remember(configuration) {
                if (TextUtils.getLayoutDirectionFromLocale(configuration.locales[0]) == View.LAYOUT_DIRECTION_RTL) {
                    LayoutDirection.Rtl
                } else {
                    LayoutDirection.Ltr
                }
            }

            CompositionLocalProvider(
                androidx.compose.ui.platform.LocalDensity provides textDensity,
                LocalContext provides localizedContext,
                LocalResources provides localizedContext.resources,
                LocalConfiguration provides configuration,
                LocalLayoutDirection provides layoutDirection,
                LocalAppTimeFormat provides appTimeFormat,
                LocalLiveTimeFormat provides appTimeFormat,
                LocalUiTimeFormat provides appTimeFormat.toUiTimeFormat()
            ) {
                FastPlayerTheme(themeId = appTheme.storageValue) {
                    when (val state = databaseStartupState) {
                        DatabaseStartupState.Opening -> DatabaseStartupScreen(state = state)
                        is DatabaseStartupState.Failed -> DatabaseStartupScreen(
                            state = state,
                            onRetry = {
                                lifecycleScope.launch { databaseStartupCoordinator.open() }
                            },
                            onShareReport = ::shareLatestFailureReport
                        )
                        DatabaseStartupState.Ready -> {
                            val mandatoryUpdateNotice by appCatalogUpdatePort.notice.collectAsState(initial = null)
                            AppNavigation(
                                coordinator = appNavigationCoordinator,
                                settingsPlatformHost = settingsPlatformHost,
                                catalogPlatformHost = this@MainActivity,
                                onCloseApp = ::closeApp
                            )
                            LaunchedEffect(Unit) {
                                dispatchPendingExternalNavigationRequests()
                                window.decorView.doOnPreDraw {
                                    window.decorView.post {
                                        appStartupCoordinator.onFirstUiFrameDrawn(isTelevisionDevice())
                                    }
                                }
                                if (FastPlayerPolicy.forceUpdateEnabled) {
                                    appUpdateInstaller.refreshState()
                                    when (val release = gitHubReleaseChecker.fetchLatestRelease()) {
                                        is Result.Success -> {
                                            preferencesRepository.setCachedAppUpdateRelease(
                                                versionName = release.data.versionName,
                                                versionCode = release.data.versionCode,
                                                releaseUrl = release.data.releaseUrl,
                                                downloadUrl = release.data.downloadUrl,
                                                downloadSha256 = release.data.downloadSha256,
                                                releaseNotes = release.data.releaseNotes,
                                                publishedAt = release.data.publishedAt
                                            )
                                        }
                                        else -> Unit
                                    }
                                }
                            }
                            if (FastPlayerPolicy.forceUpdateEnabled) {
                                mandatoryUpdateNotice?.let { notice ->
                                    MandatoryUpdateDialog(
                                        notice = notice,
                                        onUpdate = {
                                            lifecycleScope.launch {
                                                when (notice.action) {
                                                    CatalogUpdateAction.DownloadLatest -> {
                                                        val downloadUrl = preferencesRepository.cachedAppUpdateDownloadUrl.first()
                                                        val releaseUrl = preferencesRepository.cachedAppUpdateReleaseUrl.first().orEmpty()
                                                        val versionCode = preferencesRepository.cachedAppUpdateVersionCode.first()
                                                        val notes = preferencesRepository.cachedAppUpdateReleaseNotes.first().orEmpty()
                                                        val publishedAt = preferencesRepository.cachedAppUpdatePublishedAt.first()
                                                        appUpdateInstaller.startDownload(
                                                            GitHubReleaseInfo(
                                                                versionName = notice.latestVersionName,
                                                                versionCode = versionCode,
                                                                releaseUrl = releaseUrl,
                                                                downloadUrl = downloadUrl,
                                                                downloadSha256 = notice.downloadSha256,
                                                                releaseNotes = notes,
                                                                publishedAt = publishedAt
                                                            )
                                                        )
                                                    }
                                                    CatalogUpdateAction.InstallLatest,
                                                    CatalogUpdateAction.InstallPermissionRequired -> {
                                                        appUpdateInstaller.installDownloadedUpdate(notice.downloadSha256)
                                                    }
                                                    CatalogUpdateAction.Downloading,
                                                    CatalogUpdateAction.None -> Unit
                                                }
                                            }
                                        },
                                        onExit = { finishAffinity() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        databaseStartupCoordinator.start()
    }

    override fun onResume() {
        super.onResume()
        applyImmersiveSystemUi()
        appStartupCoordinator.onAppForegrounded()
        lifecycleScope.launch { appVisibleBackgroundWork.resetDataSyncAllowance() }
        lifecycleScope.launch {
            databaseStartupCoordinator.state.first { it == DatabaseStartupState.Ready }
            appVisibleBackgroundWork.hostPendingDownloads {
                lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
            }
        }
    }

    private fun closeApp() {
        // OAuth runs in a separate browser task. Bring the launcher forward before
        // finishing this task so the browser's authorization page is not revealed.
        startActivity(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
        finishAffinity()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveSystemUi()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleExternalIntent(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        enterPlayerPictureInPictureModeIfEligible()
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        _pictureInPictureModeFlow.value = isInPictureInPictureMode
    }

    fun updatePlayerPictureInPictureState(
        enabled: Boolean,
        isPlaying: Boolean,
        videoWidth: Int,
        videoHeight: Int,
        pixelWidthHeightRatio: Float = 1f
    ) {
        if (!supportsPictureInPicture()) return
        playerPictureInPictureState = PlayerPictureInPictureState(
            enabled = enabled,
            isPlaying = isPlaying,
            aspectRatio = videoAspectRatioOrNull(videoWidth, videoHeight, pixelWidthHeightRatio)
        )
        applyPlayerPictureInPictureParams()
    }

    fun clearPlayerPictureInPictureState() {
        if (!supportsPictureInPicture()) return
        playerPictureInPictureState = PlayerPictureInPictureState()
        applyPlayerPictureInPictureParams()
    }

    fun openPlayer(request: PlayerNavigationRequest) {
        appNavigationCoordinator.submitExternalRequest(
            ExternalNavigationRequest.Player(request)
        )
    }

    fun enterPlayerPictureInPictureModeFromPlayer(): Boolean {
        return enterPlayerPictureInPictureModeIfEligible(requirePlaying = false)
    }

    @Suppress("DEPRECATION")
    private fun applyImmersiveSystemUi() {
        val decorView = window.decorView
        decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
            )
        WindowCompat.getInsetsController(window, decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun openCastRouteChooser() {
        startActivity(Intent(this, CastRouteChooserActivity::class.java))
    }

    private fun enterPlayerPictureInPictureModeIfEligible(requirePlaying: Boolean = true): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        if (!supportsPictureInPicture() || isInPictureInPictureMode) {
            return false
        }
        val state = playerPictureInPictureState
        if (!state.enabled || (requirePlaying && !state.isPlaying)) {
            return false
        }
        return runCatching {
            PictureInPictureCompat.enter(this, state)
        }.getOrDefault(false)
    }

    private fun applyPlayerPictureInPictureParams() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (!supportsPictureInPicture()) return
        runCatching {
            PictureInPictureCompat.apply(this, playerPictureInPictureState)
        }
    }

    private fun videoAspectRatioOrNull(
        videoWidth: Int,
        videoHeight: Int,
        pixelWidthHeightRatio: Float = 1f
    ): Rational? {
        if (videoWidth <= 0 || videoHeight <= 0) return null
        val safePixelRatio = pixelWidthHeightRatio.takeIf { it.isFinite() && it > 0f } ?: 1f
        val rawAspectRatio = (videoWidth * safePixelRatio) / videoHeight.toFloat()
        val clampedAspectRatio = rawAspectRatio
            .coerceIn(MIN_PIP_ASPECT_RATIO, MAX_PIP_ASPECT_RATIO)
        val numerator = (clampedAspectRatio * 10_000).toInt().coerceAtLeast(1)
        return Rational(numerator, 10_000)
    }

    private fun supportsPictureInPicture(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.O)
    private object PictureInPictureCompat {
        fun enter(activity: MainActivity, state: PlayerPictureInPictureState): Boolean {
            val params = build(state)
            activity.setPictureInPictureParams(params)
            return activity.enterPictureInPictureMode(params)
        }

        fun apply(activity: MainActivity, state: PlayerPictureInPictureState) {
            activity.setPictureInPictureParams(build(state))
        }

        private fun build(
            state: PlayerPictureInPictureState
        ): android.app.PictureInPictureParams {
            val builder = android.app.PictureInPictureParams.Builder()
            state.aspectRatio?.let { builder.setAspectRatio(it) }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setAutoEnterEnabled(state.enabled && state.isPlaying)
            }
            return builder.build()
        }
    }

    private fun handleExternalIntent(intent: Intent?) {
        intent ?: return
        // Parsing can copy an imported backup file (up to 16 MiB), so it runs off the main thread.
        // Each parse waits for the previous one so requests are still submitted in arrival order.
        val previous = externalIntentParseJob
        externalIntentParseJob = lifecycleScope.launch {
            previous?.join()
            val request = externalNavigationRequestParser.parseOffMainThread(intent) ?: return@launch
            pendingExternalNavigationRequests += request
            dispatchPendingExternalNavigationRequests()
        }
    }

    private var externalIntentParseJob: Job? = null

    private fun dispatchPendingExternalNavigationRequests() {
        if (databaseStartupCoordinator.state.value != DatabaseStartupState.Ready) return
        while (pendingExternalNavigationRequests.isNotEmpty()) {
            appNavigationCoordinator.submitExternalRequest(
                pendingExternalNavigationRequests.removeFirst()
            )
        }
    }

    private fun shareLatestFailureReport() {
        val file = CrashReportStore.latestReportFile(this)
        if (!file.isFile || file.length() <= 0L) return
        runCatching {
            val uri = CrashReportStore.providerUriForFile(this, file)
            startActivity(CrashReportStore.buildShareIntent(uri))
        }
    }
}

@Composable
private fun DatabaseStartupScreen(
    state: DatabaseStartupState,
    onRetry: () -> Unit = {},
    onShareReport: () -> Unit = {}
) {
    val spacing = LocalAppSpacing.current
    val retryFocusRequester = remember { FocusRequester() }
    val isFailed = state is DatabaseStartupState.Failed
    LaunchedEffect(isFailed) {
        // Rule 17: initial focus goes to the primary CTA via an explicit requester.
        if (isFailed) retryFocusRequester.requestFocus()
    }
    BrowseVisualStyle {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(spacing.xxl),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (state) {
                DatabaseStartupState.Opening -> {
                    CircularProgressIndicator()
                    Text(
                        text = stringResource(R.string.db_startup_preparing),
                        modifier = Modifier.padding(top = spacing.lg),
                        style = MaterialTheme.typography.titleLarge,
                        color = AppColors.TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                is DatabaseStartupState.Failed -> {
                    Text(
                        text = stringResource(R.string.db_startup_failed_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = AppColors.TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.db_startup_failed_message),
                        modifier = Modifier.padding(top = spacing.md),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AppColors.TextSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.padding(top = spacing.xl),
                        horizontalArrangement = Arrangement.spacedBy(spacing.md)
                    ) {
                        TvPrimaryButton(
                            onClick = onRetry,
                            modifier = Modifier.focusRequester(retryFocusRequester)
                        ) {
                            androidx.tv.material3.Text(
                                text = stringResource(R.string.db_startup_retry),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TvSecondaryButton(onClick = onShareReport) {
                            androidx.tv.material3.Text(
                                text = stringResource(R.string.db_startup_share_report),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                DatabaseStartupState.Ready -> Unit
            }
        }
    }
    }
}

@Composable
private fun MandatoryUpdateDialog(
    notice: CatalogUpdateNotice,
    onUpdate: () -> Unit,
    onExit: () -> Unit
) {
    val spacing = LocalAppSpacing.current
    val updateFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { updateFocusRequester.requestFocus() }
    }
    Dialog(
        onDismissRequest = onExit,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        BackHandler(enabled = true) { onExit() }
        Surface(
            modifier = Modifier
                .padding(spacing.xl)
                .background(AppColors.SurfaceElevated, RoundedCornerShape(16.dp)),
            color = AppColors.SurfaceElevated,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Text(
                    text = stringResource(R.string.force_update_title, notice.latestVersionName),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AppColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val bodyRes = when (notice.action) {
                    CatalogUpdateAction.Downloading -> R.string.force_update_downloading
                    CatalogUpdateAction.InstallLatest -> R.string.force_update_ready
                    CatalogUpdateAction.InstallPermissionRequired -> R.string.force_update_permission
                    else -> R.string.force_update_message
                }
                Text(
                    text = stringResource(bodyRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.padding(top = spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    if (notice.action != CatalogUpdateAction.Downloading) {
                        val actionRes = when (notice.action) {
                            CatalogUpdateAction.InstallLatest -> R.string.force_update_action_install
                            CatalogUpdateAction.InstallPermissionRequired -> R.string.force_update_action_allow
                            else -> R.string.force_update_action_update
                        }
                        TvPrimaryButton(
                            onClick = onUpdate,
                            modifier = Modifier.focusRequester(updateFocusRequester)
                        ) {
                            androidx.tv.material3.Text(
                                text = stringResource(actionRes),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        CircularProgressIndicator()
                    }
                    TvSecondaryButton(onClick = onExit) {
                        androidx.tv.material3.Text(
                            text = stringResource(R.string.force_update_action_exit),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
