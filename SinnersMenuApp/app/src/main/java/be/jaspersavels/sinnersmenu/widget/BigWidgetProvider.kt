package be.jaspersavels.sinnersmenu.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import be.jaspersavels.sinnersmenu.MainActivity
import be.jaspersavels.sinnersmenu.R

class BigWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {}
    override fun onDisabled(context: Context) {}

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager(context)
            val dataProvider = WidgetDataProvider(context, prefs)
            val data = dataProvider.getBigWidgetData()

            val views = RemoteViews(context.packageName, R.layout.widget_big)
            views.setTextViewText(R.id.widget_header, data.header)
            views.setTextViewText(R.id.widget_soup_item, data.soupItem)
            views.setTextViewText(R.id.widget_lunch_item, data.lunchItem)
            views.setTextViewText(R.id.widget_suggestion_item, data.suggestionItem)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_header, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
