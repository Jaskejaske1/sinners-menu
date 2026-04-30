package be.jaspersavels.sinnersmenu.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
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

            // Set up the RemoteViews StackView intent
            val intent = Intent(context, BigWidgetViewsService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            val views = RemoteViews(context.packageName, R.layout.widget_big)
            views.setRemoteAdapter(R.id.widget_stack_view, intent)
            views.setEmptyView(R.id.widget_stack_view, R.id.widget_empty)

            // Header and click-through to app
            val dataProvider = WidgetDataProvider(context, prefs)
            val header = dataProvider.getBigWidgetData().header
            views.setTextViewText(R.id.widget_header, header)

            val clickIntent = Intent(context, MainActivity::class.java)
            val clickPending = PendingIntent.getActivity(
                context, 0, clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_header, clickPending)

            // Template click (for fill-in intent)
            val tplIntent = Intent(context, MainActivity::class.java)
            val tplPending = PendingIntent.getActivity(
                context, 0, tplIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setPendingIntentTemplate(R.id.widget_stack_view, tplPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
            appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetId, R.id.widget_stack_view)
        }
    }
}
