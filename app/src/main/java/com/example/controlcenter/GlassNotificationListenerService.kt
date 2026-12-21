package com.example.controlcenter

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

class GlassNotificationListenerService : NotificationListenerService() {

    private var mediaSessionManager: MediaSessionManager? = null
    private var activeController: MediaController? = null

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindMediaController(controllers?.firstOrNull())
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishMediaState(activeController)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishMediaState(activeController)
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instanceRef = WeakReference(this)
        refreshNotifications()
        startMediaObserver()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        stopMediaObserver()
        if (instanceRef?.get() === this) instanceRef = null
    }

    override fun onDestroy() {
        stopMediaObserver()
        if (instanceRef?.get() === this) instanceRef = null
        super.onDestroy()
    }

    private fun startMediaObserver() {
        runCatching {
            val mgr = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
            mediaSessionManager = mgr
            val component = ComponentName(this, GlassNotificationListenerService::class.java)
            mgr.addOnActiveSessionsChangedListener(sessionsListener, component)
            bindMediaController(mgr.getActiveSessions(component).firstOrNull())
        }
    }

    private fun stopMediaObserver() {
        runCatching { activeController?.unregisterCallback(controllerCallback) }
        activeController = null
        runCatching { mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsListener) }
        mediaSessionManager = null
    }

    private fun bindMediaController(controller: MediaController?) {
        runCatching { activeController?.unregisterCallback(controllerCallback) }
        activeController = controller
        if (controller != null) {
            runCatching { controller.registerCallback(controllerCallback) }
        }
        publishMediaState(controller)
    }

    private fun publishMediaState(controller: MediaController?) {
        if (controller == null) {
            _mediaState.value = MediaPlaybackState()
            return
        }
        val metadata = controller.metadata
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Playing Audio"
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        val appName = runCatching {
            val appInfo = packageManager.getApplicationInfo(controller.packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        }.getOrDefault("")
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING

        _mediaState.value = MediaPlaybackState(
            title = title,
            artist = artist,
            appName = appName,
            isPlaying = isPlaying,
            hasSession = true
        )
    }

    private fun refreshNotifications() {
        val active = runCatching { activeNotifications }.getOrNull().orEmpty()
        val mapped = active
            .filter { !it.isOngoing }
            .sortedByDescending { it.postTime }
            .take(25)
            .map { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence("android.title")?.toString().orEmpty()
                val text = extras.getCharSequence("android.text")?.toString().orEmpty()
                val appName = runCatching {
                    val info = packageManager.getApplicationInfo(sbn.packageName, 0)
                    packageManager.getApplicationLabel(info).toString()
                }.getOrDefault(sbn.packageName)
                NotificationCardItem(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appName = appName,
                    title = title.ifBlank { appName },
                    text = text,
                    timestamp = sbn.postTime,
                    groupKey = sbn.groupKey ?: sbn.packageName
                )
            }
        _notifications.value = mapped
    }

    fun dismissNotification(key: String) {
        runCatching { cancelNotification(key) }
        _notifications.value = _notifications.value.filterNot { it.key == key }
    }

    fun clearAllNotifications() {
        runCatching { cancelAllNotifications() }
        _notifications.value = emptyList()
    }

    fun mediaPlayPause() {
        val controller = activeController ?: return
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        runCatching {
            if (playing) controller.transportControls.pause()
            else controller.transportControls.play()
        }
    }

    fun mediaSkipNext() {
        runCatching { activeController?.transportControls?.skipToNext() }
    }

    fun mediaSkipPrevious() {
        runCatching { activeController?.transportControls?.skipToPrevious() }
    }

    companion object {
        private var instanceRef: WeakReference<GlassNotificationListenerService>? = null

        private val _notifications = MutableStateFlow<List<NotificationCardItem>>(emptyList())
        val notifications: StateFlow<List<NotificationCardItem>> = _notifications.asStateFlow()

        private val _mediaState = MutableStateFlow(MediaPlaybackState())
        val mediaState: StateFlow<MediaPlaybackState> = _mediaState.asStateFlow()

        fun dismiss(key: String) {
            val svc = instanceRef?.get()
            if (svc != null) svc.dismissNotification(key)
            else _notifications.value = _notifications.value.filterNot { it.key == key }
        }

        fun clearAll() {
            val svc = instanceRef?.get()
            if (svc != null) svc.clearAllNotifications()
            else _notifications.value = emptyList()
        }

        fun togglePlayPause() {
            instanceRef?.get()?.mediaPlayPause()
        }

        fun skipNext() {
            instanceRef?.get()?.mediaSkipNext()
        }

        fun skipPrevious() {
            instanceRef?.get()?.mediaSkipPrevious()
        }
    }
}
