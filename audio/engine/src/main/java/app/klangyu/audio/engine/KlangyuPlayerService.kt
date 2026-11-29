package app.klangyu.audio.engine

import android.app.PendingIntent
import android.os.Bundle
import androidx.media3.common.Player
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Foreground media service (SPEC 7.1 + PB-05).
 *
 * Hosts the two-deck PlayerController and exposes a single MediaSession
 * to the system (notification, lock screen, Bluetooth AVRCP, Android Auto later).
 *
 * Type: mediaPlayback. Survives process death of the UI.
 */
@AndroidEntryPoint
class KlangyuPlayerService : MediaLibraryService() {

    @Inject
    lateinit var playerController: PlayerController

    private var mediaSession: MediaSession? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            // MediaSession + notification update automatically via Media3.
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                playerController.skipToNext()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()

        playerController.attachListener(playerListener)

        val sessionActivity = packageManager
            .getLaunchIntentForPackage(packageName)
            ?.let { intent ->
                PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
            }

        mediaSession = MediaSession.Builder(this, playerController.getActivePlayer())
            .setSessionActivity(sessionActivity)
            .setCallback(LibrarySessionCallback())
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaSession as? MediaLibrarySession
    }

    override fun onDestroy() {
        playerController.detachListener(playerListener)
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        playerController.release()
        super.onDestroy()
    }

    /**
     * Minimal library session callback.
     * Full browse tree (Recent / Playlists / Albums / Artists) is P1 (PB-10).
     */
    private inner class LibrarySessionCallback : MediaLibrarySession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            val availableCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
                .buildUpon()
                .add(SessionCommand(CUSTOM_COMMAND_SKIP_PREV, Bundle.EMPTY))
                .add(SessionCommand(CUSTOM_COMMAND_SKIP_NEXT, Bundle.EMPTY))
                .build()
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(availableCommands)
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            when (customCommand.customAction) {
                CUSTOM_COMMAND_SKIP_PREV -> playerController.skipToPrevious()
                CUSTOM_COMMAND_SKIP_NEXT -> playerController.skipToNext()
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }

    companion object {
        const val CUSTOM_COMMAND_SKIP_PREV = "app.klangyu.player.SKIP_PREV"
        const val CUSTOM_COMMAND_SKIP_NEXT = "app.klangyu.player.SKIP_NEXT"
    }
}
