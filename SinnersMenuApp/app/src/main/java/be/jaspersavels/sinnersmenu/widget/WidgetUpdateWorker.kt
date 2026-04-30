package be.jaspersavels.sinnersmenu.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.appwidget.AppWidgetManager
import be.jaspersavels.sinnersmenu.data.api.RetrofitClient
import be.jaspersavels.sinnersmenu.data.api.MenuRequest
import be.jaspersavels.sinnersmenu.data.cache.MenuCache
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WidgetUpdateWorker : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prefsManager = PreferencesManager(context)
        val location = prefsManager.location
        if (location.isEmpty()) return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val service = RetrofitClient.createService()
                val responseBody = service.getMenuRaw(MenuRequest(location))
                val responseText = responseBody.string()

                // Handle double-encoded JSON string (starts with ")
                val jsonText = if (responseText.startsWith("\"")) {
                    Gson().fromJson(responseText, String::class.java)
                } else {
                    responseText
                }

                val listType = object : TypeToken<List<be.jaspersavels.sinnersmenu.data.api.MenuApiResponse>>() {}.type
                val response: List<be.jaspersavels.sinnersmenu.data.api.MenuApiResponse> = Gson().fromJson(jsonText, listType)
                if (response.isNotEmpty()) {
                    val cache = MenuCache(prefsManager)
                    cache.cacheMenu(response)
                    triggerWidgetUpdate(context)
                }
            } catch (e: Exception) {
                // Silent fail on background refresh
            }
        }
    }

    private fun triggerWidgetUpdate(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context)

        val smallIds = appWidgetManager.getAppWidgetIds(
            android.content.ComponentName(context, SmallWidgetProvider::class.java)
        )
        val bigIds = appWidgetManager.getAppWidgetIds(
            android.content.ComponentName(context, BigWidgetProvider::class.java)
        )

        if (smallIds.isNotEmpty()) {
            val intent = Intent(context, SmallWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, smallIds)
            }
            context.sendBroadcast(intent)
        }
        if (bigIds.isNotEmpty()) {
            val intent = Intent(context, BigWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, bigIds)
            }
            context.sendBroadcast(intent)
        }
    }

    companion object {
        fun requestWidgetRefresh(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)

            val smallIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, SmallWidgetProvider::class.java)
            )
            val bigIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, BigWidgetProvider::class.java)
            )

            if (smallIds.isNotEmpty()) {
                val intent = Intent(context, SmallWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, smallIds)
                }
                context.sendBroadcast(intent)
            }
            if (bigIds.isNotEmpty()) {
                val intent = Intent(context, BigWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, bigIds)
                }
                context.sendBroadcast(intent)
            }
        }

        fun scheduleAlarm(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            listOf(6 to 0, 14 to 1).forEach { (hour, requestCode) ->
                val intent = Intent(context, WidgetUpdateWorker::class.java)
                val pending = PendingIntent.getBroadcast(
                    context, requestCode, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val calendar = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, hour)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    if (before(java.util.Calendar.getInstance())) {
                        add(java.util.Calendar.DAY_OF_YEAR, 1)
                    }
                }
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pending
                )
            }
        }
    }
}