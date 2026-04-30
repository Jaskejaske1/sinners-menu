package be.jaspersavels.sinnersmenu.widget

import android.content.Context
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import be.jaspersavels.sinnersmenu.R

class BigWidgetViewsFactory(
    private val context: Context,
    private val prefsManager: be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
) : RemoteViewsService.RemoteViewsFactory {

    private var items: List<CategoryWidgetItem> = emptyList()

    override fun onCreate() {
        loadData()
    }

    override fun onDataSetChanged() {
        loadData()
    }

    private fun loadData() {
        val provider = WidgetDataProvider(context, prefsManager)
        items = provider.getBigWidgetData().categories
    }

    override fun onDestroy() {}

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val item = items[position]
        val views = RemoteViews(context.packageName, R.layout.widget_big_category_row)
        views.setTextViewText(R.id.category_label, item.label)
        views.setTextViewText(R.id.category_item, item.itemText)
        return views
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = position.toLong()

    override fun hasStableIds(): Boolean = true
}
