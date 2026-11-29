package app.klangyu.audio.engine

import android.app.PendingIntent
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import app.klangyu.core.datastore.QueuePreferences
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class KlangyuPlayerService : MediaLibraryService() {

    @Inject lateinit var playerController: PlayerController
    @Inject lateinit var queuePreferences: QueuePreferences

    private var mediaSession: MediaLibrarySession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) playerController.skipToNext()
        }
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (!isPlaying) serviceScope.launch { queuePreferences.save(playerController.queue.value) }
        }
    }

    override fun onCreate() {
        super.onCreate()
        playerController.attachListener(playerListener)
        serviceScope.launch {
            val saved = queuePreferences.queueState.first()
            if (saved.trackIds.isNotEmpty()) playerController.restoreQueue(saved)
        }
        val sessionActivity = packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
            PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        mediaSession = MediaLibrarySession.Builder(this, playerController.getActivePlayer(), LibrarySessionCallback())
            .setSessionActivity(sessionActivity).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? = mediaSession

    override fun onDestroy() {
        serviceScope.launch { queuePreferences.save(playerController.queue.value) }
        playerController.detachListener(playerListener)
        mediaSession?.run { release(); mediaSession = null }
        playerController.release()
        super.onDestroy()
    }

    private inner class LibrarySessionCallback : MediaLibrarySession.Callback {
        override fun onConnect(session: MediaSession, controller: MediaSession.ControllerInfo): MediaSession.ConnectionResult {
            val cmds = MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS.buildUpon()
                .add(SessionCommand(CUSTOM_SKIP_PREV, Bundle.EMPTY))
                .add(SessionCommand(CUSTOM_SKIP_NEXT, Bundle.EMPTY)).build()
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session).setAvailableSessionCommands(cmds).build()
        }

        override fun onCustomCommand(session: MediaSession, controller: MediaSession.ControllerInfo, customCommand: SessionCommand, args: Bundle): ListenableFuture<SessionResult> {
            when (customCommand.customAction) {
                CUSTOM_SKIP_PREV -> playerController.skipToPrevious()
                CUSTOM_SKIP_NEXT -> playerController.skipToNext()
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }

        override fun onGetLibraryRoot(session: MediaLibrarySession, browser: MediaSession.ControllerInfo, params: LibraryParams?): ListenableFuture<LibraryResult<MediaItem>> {
            val root = MediaItem.Builder().setMediaId("root")
                .setMediaMetadata(MediaMetadata.Builder().setTitle("Klangyu").setIsBrowsable(true).setIsPlayable(false).build()).build()
            return Futures.immediateFuture(LibraryResult.ofItem(root, params))
        }

        override fun onGetChildren(session: MediaLibrarySession, browser: MediaSession.ControllerInfo, parentId: String, page: Int, pageSize: Int, params: LibraryParams?): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
            val items = if (parentId == "root") listOf(
                MediaItem.Builder().setMediaId("queue").setMediaMetadata(MediaMetadata.Builder().setTitle("Queue").setIsBrowsable(true).setIsPlayable(false).build()).build(),
                MediaItem.Builder().setMediaId("recent").setMediaMetadata(MediaMetadata.Builder().setTitle("Recently played").setIsBrowsable(true).setIsPlayable(false).build()).build(),
            ) else emptyList()
            return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.copyOf(items), params))
        }
    }

    companion object {
        const val CUSTOM_SKIP_PREV = "app.klangyu.player.SKIP_PREV"
        const val CUSTOM_SKIP_NEXT = "app.klangyu.player.SKIP_NEXT"
    }
}
