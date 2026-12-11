package com.example.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.model.AppCategory
import com.example.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {
  suspend fun loadInstalledApps(): List<InstalledApp> =
    withContext(Dispatchers.IO) {
      val pm = context.packageManager
      val intent =
        Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }

      val resolved: List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
          @Suppress("DEPRECATION")
          pm.queryIntentActivities(intent, 0)
        }

      val ownPackage = context.packageName
      resolved
        .asSequence()
        .filter { it.activityInfo != null && it.activityInfo.packageName != ownPackage }
        .map { resolveInfo ->
          val activityInfo = resolveInfo.activityInfo
          val appInfo = activityInfo.applicationInfo
          val label = resolveInfo.loadLabel(pm)?.toString()?.trim().orEmpty()
          val icon = runCatching { resolveInfo.loadIcon(pm) }.getOrNull()
          val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
          InstalledApp(
            packageName = activityInfo.packageName,
            activityName = activityInfo.name,
            label = label.ifEmpty { activityInfo.packageName },
            category = classifyApp(appInfo, activityInfo.packageName, label),
            icon = icon,
            isSystemApp = isSystem,
          )
        }
        .distinctBy { "${it.packageName}/${it.activityName}" }
        .sortedBy { it.label.lowercase() }
        .toList()
    }

  fun launchApp(packageName: String, activityName: String? = null): Boolean {
    return runCatching {
        val intent =
          if (!activityName.isNullOrBlank()) {
            Intent(Intent.ACTION_MAIN).apply {
              addCategory(Intent.CATEGORY_LAUNCHER)
              component = ComponentName(packageName, activityName)
              flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
          } else {
            context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
              flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
          }
        if (intent != null) {
          context.startActivity(intent)
          true
        } else {
          false
        }
      }
      .getOrDefault(false)
  }

  fun openAppInfo(packageName: String) {
    runCatching {
      val intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.fromParts("package", packageName, null)
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }

  fun openHomeLauncherSettings() {
    runCatching {
      val intent =
        Intent(Settings.ACTION_HOME_SETTINGS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
      context.startActivity(intent)
    }
  }

  fun openSystemSettings(action: String = Settings.ACTION_SETTINGS) {
    runCatching {
      val intent = Intent(action).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
      context.startActivity(intent)
    }
  }

  private fun classifyApp(
    appInfo: ApplicationInfo,
    packageName: String,
    label: String,
  ): AppCategory {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      when (appInfo.category) {
        ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
        ApplicationInfo.CATEGORY_AUDIO,
        ApplicationInfo.CATEGORY_VIDEO,
        ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
        ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
        ApplicationInfo.CATEGORY_NEWS,
        ApplicationInfo.CATEGORY_MAPS -> return AppCategory.TOOLS
      }
    }

    val text = "$packageName $label".lowercase()
    return when {
      listOf("whatsapp", "telegram", "signal", "messenger", "dialer", "phone", "contacts", "sms", "mms", "chat", "discord", "instagram", "facebook", "snap", "twitter", "x.", "mail", "gmail")
        .any { text.contains(it) } -> AppCategory.SOCIAL
      listOf("camera", "gallery", "photos", "music", "spotify", "youtube", "video", "vlc", "media", "podcast", "netflix", "recorder")
        .any { text.contains(it) } -> AppCategory.MEDIA
      listOf("docs", "sheets", "slides", "notes", "keep", "calendar", "drive", "notion", "office", "pdf", "todo", "tasks")
        .any { text.contains(it) } -> AppCategory.PRODUCTIVITY
      listOf("game", "playgames", "arcade", "chess", "puzzle")
        .any { text.contains(it) } -> AppCategory.GAMES
      listOf("settings", "vending", "store", "system", "security", "updater", "wellbeing")
        .any { text.contains(it) } || (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ->
        AppCategory.SYSTEM
      else -> AppCategory.TOOLS
    }
  }
}
