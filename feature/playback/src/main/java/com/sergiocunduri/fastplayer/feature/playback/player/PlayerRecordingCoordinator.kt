package com.sergiocunduri.fastplayer.feature.playback.player

import com.sergiocunduri.fastplayer.domain.manager.ConnectionCheck
import com.sergiocunduri.fastplayer.domain.manager.ConnectionChange
import com.sergiocunduri.fastplayer.domain.manager.RecordingManager
import com.sergiocunduri.fastplayer.domain.manager.ScheduledRecordingConflict
import com.sergiocunduri.fastplayer.domain.model.LivePlaybackIdentity
import com.sergiocunduri.fastplayer.domain.model.RecordingItem
import com.sergiocunduri.fastplayer.domain.model.RecordingRequest
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.usecase.ScheduleRecording
import com.sergiocunduri.fastplayer.domain.usecase.ScheduleRecordingCommand
import com.sergiocunduri.fastplayer.domain.usecase.ScheduleRecordingWindow
import com.sergiocunduri.fastplayer.domain.usecase.ScheduleRecordingWindowCommand
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject

/** Owns recording observation and player-originated recording commands. */
class PlayerRecordingCoordinator @Inject constructor(
    private val recordingManager: RecordingManager,
    private val scheduleRecording: ScheduleRecording,
    private val scheduleRecordingWindow: ScheduleRecordingWindow
) {
    internal fun observeRecordingItems(): Flow<List<RecordingItem>> =
        recordingManager.observeRecordingItems()

    internal suspend fun startManualRecording(request: RecordingRequest): Result<RecordingItem> =
        recordingManager.startManualRecording(request)

    internal suspend fun scheduleRecording(command: ScheduleRecordingCommand): Result<RecordingItem> =
        scheduleRecording.invoke(command)

    internal suspend fun scheduleRecordingWindow(command: ScheduleRecordingWindowCommand): Result<RecordingItem> =
        scheduleRecordingWindow.invoke(command)

    /** Due scheduled recordings that need the viewer to choose between them and the playing channel. */
    internal val connectionConflicts: SharedFlow<ScheduledRecordingConflict>
        get() = recordingManager.connectionConflicts

    internal suspend fun checkConnections(
        change: ConnectionChange,
        currentPlayback: LivePlaybackIdentity?
    ): ConnectionCheck = recordingManager.checkConnections(change, currentPlayback)

    internal fun resolveScheduledConflict(recordingId: String, switchToRecording: Boolean): Boolean =
        recordingManager.resolveScheduledConflict(recordingId, switchToRecording)

    internal suspend fun stopRecording(recordingId: String): Result<Unit> =
        recordingManager.stopRecording(recordingId)

    /** Android 15+ background allowance projection for a just scheduled or started recording. */
    internal suspend fun mayExceedBackgroundTimeAllowance(result: Result<RecordingItem>): Boolean {
        val item = (result as? Result.Success)?.data ?: return false
        return runCatching { recordingManager.mayExceedBackgroundTimeAllowance(item.id) }.getOrDefault(false)
    }
}
