package com.sergiocunduri.fastplayer.app.settings

import com.sergiocunduri.fastplayer.app.R
import android.content.Context
import android.net.Uri
import com.sergiocunduri.fastplayer.app.BuildConfig
import com.sergiocunduri.fastplayer.app.device.removableAppStorageDirs
import com.sergiocunduri.fastplayer.app.util.OfficialBuildStatus
import com.sergiocunduri.fastplayer.app.util.OfficialBuildVerifier
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsBackupFileHost
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsBuildInfo
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsOfficialBuildStatus
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsPlatformHost
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsRecordingPlaybackRequest
import java.io.File

/**
 * App-owned bridge for Activity and Android framework operations required by
 * the settings feature. The root navigation layer supplies the callbacks for
 * operations that need an Activity or an Activity Result launcher.
 */
class AppSettingsPlatformHost(
    private val context: Context,
    override val backupFiles: SettingsBackupFileHost,
    private val playRecordingOperation: (SettingsRecordingPlaybackRequest) -> Unit = {},
    private val shareBackupOperation: (Uri) -> Result<Unit> = {
        Result.error(context.getString(R.string.settings_backup_share_failed))
    },
    private val shareCrashReportOperation: () -> Result<Unit> = {
        Result.error(context.getString(R.string.settings_crash_report_share_failed))
    },
) : SettingsPlatformHost {
    override val buildInfo: SettingsBuildInfo = SettingsBuildInfo(
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        applicationId = BuildConfig.APPLICATION_ID,
        buildType = BuildConfig.BUILD_TYPE,
        buildTimestampUtc = BuildConfig.BUILD_TIMESTAMP_UTC,
        updateChannel = BuildConfig.APP_UPDATE_CHANNEL,
    )

    override fun officialBuildStatus(): SettingsOfficialBuildStatus =
        when (OfficialBuildVerifier.verify(context).status) {
            OfficialBuildStatus.OFFICIAL -> SettingsOfficialBuildStatus.OFFICIAL
            OfficialBuildStatus.UNOFFICIAL -> SettingsOfficialBuildStatus.UNOFFICIAL
            OfficialBuildStatus.VERIFICATION_UNAVAILABLE ->
                SettingsOfficialBuildStatus.VERIFICATION_UNAVAILABLE
        }

    override fun playRecording(request: SettingsRecordingPlaybackRequest) {
        playRecordingOperation(request)
    }

    override fun shareBackup(uri: Uri): Result<Unit> =
        shareBackupOperation(uri)

    override fun shareCrashReport(): Result<Unit> =
        shareCrashReportOperation()

    override fun removableBackupDirectory(): File? {
        if (!context.packageManager.hasSystemFeature("amazon.hardware.fire_tv")) return null
        return context.removableAppStorageDirs().firstOrNull()
    }
}
