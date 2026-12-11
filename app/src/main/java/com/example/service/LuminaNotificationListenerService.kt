package com.example.service

import android.app.Notification
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveNotificationItem(
  val key: String,
  val packageName: String,
  val appName: String,
  val appIcon: Drawable?,
  val title: String,
  val text: String,
  val postTime: Long,
  val isOngoing: Boolean,
  val contentIntent: PendingIntent?,
)

data class NowPlayingInfo(
  val packageName: String,
  val appName: String,
  val title: String,
  val artist: String,
  val albumArt: Bitmap?,
  val isPlaying: Boolean,
)

object NotificationCenterBridge {
  private val _isConnected = MutableStateFlow(false)
  val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

  private val _notifications = MutableStateFlow<List<ActiveNotificationItem>>(emptyList())
  val notifications: StateFlow<List<ActiveNotificationItem>> = _notifications.asStateFlow()

  private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
  val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts.asStateFlow()

  private val _latestBanner = MutableStateFlow<ActiveNotificationItem?>(null)
  val latestBanner: StateFlow<ActiveNotificationItem?> = _latestBanner.asStateFlow()

  private val _nowPlaying = MutableStateFlow<NowPlayingInfo?>(null)
  val nowPlaying: StateFlow<NowPlayingInfo?> = _nowPlaying.asStateFlow()

  internal var serviceInstance: LuminaNotificationListenerService? = null
  internal var activeController: MediaController? = null

  fun updateConnected(connected: Boolean) {
    _isConnected.value = connected
  }

  fun updateNotifications(list: List<ActiveNotificationItem>) {
    _notifications.value = list
    val counts = mutableMapOf<String, Int>()
    list.filter { !it.isOngoing }.forEach { item ->
      counts[item.packageName] = (counts[item.packageName] ?: 0) + 1
    }
    _badgeCounts.value = counts
  }

  fun postIncomingBanner(item: ActiveNotificationItem?) {
    _latestBanner.value = item
  }

  fun dismissIncomingBanner() {
    _latestBanner.value = null
  }

  fun updateNowPlaying(info: NowPlayingInfo?) {
    _nowPlaying.value = info
  }

  fun cancelNotificationByKey(key: String) {
    runCatching { serviceInstance?.cancelNotification(key) }
  }

  fun cancelAll() {
    runCatching { serviceInstance?.cancelAllNotifications() }
  }

  fun togglePlayPause(): Boolean {
    val ctrl = activeController ?: return false
    val state = ctrl.playbackState?.state
    if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
      ctrl.transportControls.pause()
    } else {
      ctrl.transportControls.play()
    }
    return true
  }

  fun skipNext(): Boolean {
    val ctrl = activeController ?: return false
    ctrl.transportControls.skipToNext()
    return true
  }

  fun skipPrevious(): Boolean {
    val ctrl = activeController ?: return false
    ctrl.transportControls.skipToPrevious()
    return true
  }
}

class LuminaNotificationListenerService : NotificationListenerService() {
  private var mediaSessionManager: MediaSessionManager? = null
  private var activeMediaCallback: MediaController.Callback? = null

  private val sessionsListener =
    MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
      attachPrimaryController(controllers.orEmpty())
    }

  override fun onListenerConnected() {
    super.onListenerConnected()
    NotificationCenterBridge.serviceInstance = this
    NotificationCenterBridge.updateConnected(true)
    refreshAllNotifications()
    setupMediaSessionTracking()
  }

  override fun onListenerDisconnected() {
    super.onListenerDisconnected()
    NotificationCenterBridge.updateConnected(false)
    NotificationCenterBridge.serviceInstance = null
    teardownMediaSessionTracking()
  }

  override fun onDestroy() {
    super.onDestroy()
    teardownMediaSessionTracking()
    if (NotificationCenterBridge.serviceInstance === this) {
      NotificationCenterBridge.serviceInstance = null
    }
  }

  override fun onNotificationPosted(sbn: StatusBarNotification?) {
    super.onNotificationPosted(sbn)
    refreshAllNotifications()
    if (sbn != null && sbn.packageName != packageName && !sbn.isOngoing) {
      val mapped = mapStatusBarNotification(sbn)
      if (mapped.title.isNotBlank() || mapped.text.isNotBlank()) {
        NotificationCenterBridge.postIncomingBanner(mapped)
      }
    }
  }

  override fun onNotificationRemoved(sbn: StatusBarNotification?) {
    super.onNotificationRemoved(sbn)
    refreshAllNotifications()
  }

  private fun refreshAllNotifications() {
    val list =
      runCatching { activeNotifications?.toList().orEmpty() }
        .getOrDefault(emptyList())
        .filter { it.packageName != packageName }
        .sortedByDescending { it.postTime }
        .map { mapStatusBarNotification(it) }
    NotificationCenterBridge.updateNotifications(list)
  }

  private fun mapStatusBarNotification(sbn: StatusBarNotification): ActiveNotificationItem {
    val extras = sbn.notification.extras
    val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
    val text =
      (extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)
          ?: extras?.getCharSequence(Notification.EXTRA_TEXT))
        ?.toString()
        ?.trim()
        .orEmpty()
    val pm = packageManager
    val appInfo =
      runCatching { pm.getApplicationInfo(sbn.packageName, 0) }.getOrNull()
    val appLabel =
      appInfo?.let { runCatching { pm.getApplicationLabel(it).toString() }.getOrNull() }
        ?: sbn.packageName
    val appIcon =
      runCatching { pm.getApplicationIcon(sbn.packageName) }.getOrNull()

    return ActiveNotificationItem(
      key = sbn.key,
      packageName = sbn.packageName,
      appName = appLabel,
      appIcon = appIcon,
      title = title.ifBlank { appLabel },
      text = text,
      postTime = sbn.postTime,
      isOngoing = sbn.isOngoing,
      contentIntent = sbn.notification.contentIntent,
    )
  }

  private fun setupMediaSessionTracking() {
    runCatching {
      val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
      mediaSessionManager = manager
      val component = ComponentName(this, LuminaNotificationListenerService::class.java)
      manager.addOnActiveSessionsChangedListener(sessionsListener, component)
      attachPrimaryController(manager.getActiveSessions(component))
    }
  }

  private fun teardownMediaSessionTracking() {
    runCatching {
      mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
      activeMediaCallback?.let { cb -> NotificationCenterBridge.activeController?.unregisterCallback(cb) }
    }
    NotificationCenterBridge.activeController = null
    activeMediaCallback = null
  }

  private fun attachPrimaryController(controllers: List<MediaController>) {
    activeMediaCallback?.let { cb ->
      runCatching { NotificationCenterBridge.activeController?.unregisterCallback(cb) }
    }

    val chosen =
      controllers.firstOrNull {
        val st = it.playbackState?.state
        st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING
      } ?: controllers.firstOrNull()

    NotificationCenterBridge.activeController = chosen
    if (chosen == null) {
      NotificationCenterBridge.updateNowPlaying(null)
      return
    }

    val callback =
      object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
          publishMediaState(chosen)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
          publishMediaState(chosen)
        }

        override fun onSessionDestroyed() {
          NotificationCenterBridge.activeController = null
          NotificationCenterBridge.updateNowPlaying(null)
        }
      }
    activeMediaCallback = callback
    chosen.registerCallback(callback)
    publishMediaState(chosen)
  }

  private fun publishMediaState(controller: MediaController) {
    val metadata = controller.metadata
    val state = controller.playbackState?.state
    val isPlaying =
      state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
    val title =
      metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
        ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        ?: ""
    val artist =
      metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
        ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
        ?: ""
    val art =
      metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
        ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)

    val appName =
      runCatching {
          val info = packageManager.getApplicationInfo(controller.packageName, 0)
          packageManager.getApplicationLabel(info).toString()
        }
        .getOrDefault(controller.packageName)

    if (title.isBlank() && !isPlaying) {
      NotificationCenterBridge.updateNowPlaying(null)
    } else {
      NotificationCenterBridge.updateNowPlaying(
        NowPlayingInfo(
          packageName = controller.packageName,
          appName = appName,
          title = title.ifBlank { appName },
          artist = artist,
          albumArt = art,
          isPlaying = isPlaying,
        )
      )
    }
  }
}
