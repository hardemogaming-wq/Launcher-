package com.example.data.repository

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class SystemHardwareStatus(
  val volumeFraction: Float = 0.6f,
  val isSilent: Boolean = false,
  val isTorchOn: Boolean = false,
  val isWifiConnected: Boolean = true,
  val isCellularConnected: Boolean = false,
  val isNotificationAccessGranted: Boolean = false,
  val isDefaultHome: Boolean = false,
)

class SystemControlRepository(private val context: Context) {
  private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
  private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
  private val connectivityManager =
    context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

  private var torchCameraId: String? = findTorchCameraId()
  private var currentTorchState: Boolean = false

  private fun findTorchCameraId(): String? {
    val cm = cameraManager ?: return null
    return runCatching {
        cm.cameraIdList.firstOrNull { id ->
          val chars = cm.getCameraCharacteristics(id)
          val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
          val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
          hasFlash && lensFacing == CameraCharacteristics.LENS_FACING_BACK
        } ?: cm.cameraIdList.firstOrNull()
      }
      .getOrNull()
  }

  fun readSnapshot(): SystemHardwareStatus {
    val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
    val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
    val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL

    val network = connectivityManager?.activeNetwork
    val caps = network?.let { connectivityManager?.getNetworkCapabilities(it) }
    val wifiOn = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val cellOn = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

    val notifGranted =
      NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

    return SystemHardwareStatus(
      volumeFraction = (curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f),
      isSilent = ringerMode != AudioManager.RINGER_MODE_NORMAL,
      isTorchOn = currentTorchState,
      isWifiConnected = wifiOn,
      isCellularConnected = cellOn,
      isNotificationAccessGranted = notifGranted,
      isDefaultHome = isDefaultHomeLauncher(),
    )
  }

  fun observeTorchChanges(): Flow<Boolean> = callbackFlow {
    trySend(currentTorchState)
    val cm = cameraManager
    if (cm == null) {
      awaitClose {}
      return@callbackFlow
    }
    val callback =
      object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
          if (torchCameraId == null || cameraId == torchCameraId) {
            currentTorchState = enabled
            trySend(enabled)
          }
        }
      }
    runCatching { cm.registerTorchCallback(callback, null) }
    awaitClose { runCatching { cm.unregisterTorchCallback(callback) } }
  }

  fun setVolumeFraction(fraction: Float): Float {
    val am = audioManager ?: return fraction
    val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val target = (fraction.coerceIn(0f, 1f) * max).toInt().coerceIn(0, max)
    am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    return target.toFloat() / max.toFloat()
  }

  fun stepVolume(raise: Boolean): Float {
    val am = audioManager ?: return 0.5f
    val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
    val next = if (raise) (cur + 1).coerceAtMost(max) else (cur - 1).coerceAtLeast(0)
    am.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
    return next.toFloat() / max.toFloat()
  }

  fun toggleSilentMode(): Boolean {
    val am = audioManager ?: return false
    val currentlySilent = am.ringerMode != AudioManager.RINGER_MODE_NORMAL
    return runCatching {
        am.ringerMode =
          if (currentlySilent) AudioManager.RINGER_MODE_NORMAL else AudioManager.RINGER_MODE_VIBRATE
        !currentlySilent
      }
      .getOrDefault(currentlySilent)
  }

  fun toggleFlashlight(): Boolean {
    val cm = cameraManager ?: return false
    val id = torchCameraId ?: findTorchCameraId()?.also { torchCameraId = it } ?: return false
    val next = !currentTorchState
    return runCatching {
        cm.setTorchMode(id, next)
        currentTorchState = next
        next
      }
      .getOrDefault(currentTorchState)
  }

  fun isDefaultHomeLauncher(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
      if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
        return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
      }
    }
    val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = context.packageManager.resolveActivity(homeIntent, 0)
    return resolved?.activityInfo?.packageName == context.packageName
  }

  fun createRequestDefaultHomeIntent(): Intent {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
      if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
        return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
      }
    }
    return Intent(Settings.ACTION_HOME_SETTINGS)
  }

  fun openNotificationListenerSettings() {
    runCatching {
      val intent =
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }

  fun launchCamera() {
    runCatching {
      val intent =
        Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }
}
