package com.example.widget

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Build

class LauncherAppWidgetHost(private val context: Context) :
  AppWidgetHost(context.applicationContext, APPWIDGET_HOST_ID) {

  val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context.applicationContext)

  fun getInstalledProviders(): List<AppWidgetProviderInfo> {
    return runCatching { appWidgetManager.installedProviders }
      .getOrDefault(emptyList())
      .sortedBy { it.loadLabel(context.packageManager).lowercase() }
  }

  fun createHostView(appWidgetId: Int): AppWidgetHostView? {
    val info = appWidgetManager.getAppWidgetInfo(appWidgetId) ?: return null
    return createView(context, appWidgetId, info)
  }

  fun startListeningSafe() {
    runCatching { startListening() }
  }

  fun stopListeningSafe() {
    runCatching { stopListening() }
  }

  fun hasConfigureActivity(info: AppWidgetProviderInfo): Boolean {
    val hasOptionalConfig =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        (info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL) != 0
      } else {
        false
      }
    return info.configure != null && !hasOptionalConfig
  }

  companion object {
    const val APPWIDGET_HOST_ID = 1024
  }
}
