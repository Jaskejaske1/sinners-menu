package be.jaspersavels.sinnersmenu.widget

import android.content.Intent
import android.widget.RemoteViewsService

class BigWidgetViewsService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        val prefsManager = be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager(applicationContext)
        return BigWidgetViewsFactory(this, prefsManager)
    }
}