# Big Widget: Dynamic All-Categories Display Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the big (4×2) widget render ALL categories dynamically from the API response for the current day, instead of hardcoding 3 fixed categories.

**Architecture:** The widget uses a `RemoteViews` `StackView` (backed by an `RemoteViewsService`) to render a dynamic list of category rows. `BigWidgetProvider` passes today's categories to `WidgetConfigActivity` for widget configuration. `WidgetDataProvider` returns all categories for the current day as a list.

**Tech Stack:** Android AppWidget, RemoteViews, StackView, WidgetConfigActivity, PreferencesManager

---

## File Impact Map

- **Modify:** `app/src/main/res/layout/widget_big.xml` — Replace static TextViews with a `StackView` for dynamic category rows
- **Create:** `app/src/main/res/layout/widget_big_category_row.xml` — Single category row: label + item text
- **Modify:** `app/src/main/java/.../widget/BigWidgetProvider.kt` — Update to use StackView and WidgetConfigActivity receiver
- **Modify:** `app/src/main/java/.../widget/WidgetDataProvider.kt` — Change `getBigWidgetData()` to return `List<CategoryWidgetItem>` instead of 3 fixed fields; remove hardcoded category lookups
- **Create:** `app/src/main/java/.../widget/BigWidgetViewsFactory.kt` — RemoteViewsFactory that builds RemoteViews for each category row
- **Create:** `app/src/main/java/.../widget/WidgetConfigActivity.kt` — Configuration activity shown before adding widget; lets user pick campus/language before widget is created
- **Create:** `app/src/main/res/xml/widget_big_config.xml` — AppWidgetProvider info pointing to WidgetConfigActivity
- **Modify:** `app/src/main/AndroidManifest.xml` — Register WidgetConfigActivity and update BigWidgetProvider with `android:configure` attribute
- **Modify:** `app/src/main/res/values/strings.xml` — Add string for widget config activity label

---

## Task 1: Define CategoryWidgetItem data class

**Files:**
- Modify: `app/src/main/java/.../widget/WidgetDataProvider.kt`

- [ ] **Step 1: Add CategoryWidgetItem data class at bottom of WidgetDataProvider.kt**

```kotlin
data class CategoryWidgetItem(
    val label: String,      // localized category name (e.g. "Soep", "Lunch van de dag")
    val itemText: String    // shortDescriptionNL or shortDescriptionEN
)
```

- [ ] **Step 2: Run test**

Run: `./gradlew :app:compileDebugKotlin 2>&1 | grep -E "error|BUILD"`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

---

## Task 2: Replace BigWidgetData with dynamic CategoryWidgetItem list

**Files:**
- Modify: `app/src/main/java/.../widget/WidgetDataProvider.kt`

- [ ] **Step 1: Replace BigWidgetData data class**

```kotlin
data class BigWidgetData(
    val header: String = "",
    val categories: List<CategoryWidgetItem> = emptyList()
)
```

- [ ] **Step 2: Replace getBigWidgetData() implementation**

```kotlin
fun getBigWidgetData(): BigWidgetData {
    val cached = getCachedMenu() ?: return BigWidgetData()
    val language = preferencesManager.language
    val today = LocalDate.now().dayOfWeek
    val todayDate = LocalDate.now()

    val dayAbbrev = today.getDutchDayAbbreviation()
    val header = "${cached.kitchenDescription} — $dayAbbrev ${todayDate.format(DateTimeFormatter.ofPattern("d/M"))}"

    val categories = cached.categories
    val items = cached.items
    val dayMenu = getDayMenuMap(items, today)

    // Collect ALL categories for today, skip empty ones
    val categoryItems = categories.mapNotNull { (catId, category) ->
        val item = dayMenu[catId]
        if (item != null) {
            val label = if (language == "nl") category.nameNL else category.nameEN
            val itemText = getDescription(item, language)
            if (itemText.isNotBlank()) {
                CategoryWidgetItem(label = label, itemText = itemText)
            } else null
        } else null
    }

    return BigWidgetData(header = header, categories = categoryItems)
}
```

- [ ] **Step 3: Run test**

Run: `./gradlew :app:compileDebugKotlin 2>&1 | grep -E "error|BUILD"`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

---

## Task 3: Create category row layout

**Files:**
- Create: `app/src/main/res/layout/widget_big_category_row.xml`

- [ ] **Step 1: Create widget_big_category_row.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:paddingVertical="4dp">

    <TextView
        android:id="@+id/category_label"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="11sp"
        android:textStyle="bold"
        android:textColor="#757575" />

    <TextView
        android:id="@+id/category_item"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="12sp"
        android:maxLines="1"
        android:ellipsize="end"
        android:textColor="#212121" />

</LinearLayout>
```

- [ ] **Step 2: Commit**

---

## Task 4: Create RemoteViewsFactory for StackView

**Files:**
- Create: `app/src/main/java/.../widget/BigWidgetViewsFactory.kt`

- [ ] **Step 1: Create BigWidgetViewsFactory.kt**

```kotlin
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
```

- [ ] **Step 2: Run test**

Run: `./gradlew :app:compileDebugKotlin 2>&1 | grep -E "error|BUILD"`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

---

## Task 5: Update BigWidgetProvider to use StackView

**Files:**
- Modify: `app/src/main/java/.../widget/BigWidgetProvider.kt`

- [ ] **Step 1: Replace BigWidgetProvider.kt**

```kotlin
package be.jaspersavels.sinnersmenu.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.appwidget.AppWidgetProviderInfo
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
```

- [ ] **Step 2: Run test**

Run: `./gradlew :app:compileDebugKotlin 2>&1 | grep -E "error|BUILD"`
Expected: BUILD SUCCESSFUL (or compile errors on BigWidgetViewsService — next task fixes this)

- [ ] **Step 3: Commit**

---

## Task 6: Create BigWidgetViewsService

**Files:**
- Create: `app/src/main/java/.../widget/BigWidgetViewsService.kt`

- [ ] **Step 1: Create BigWidgetViewsService.kt**

```kotlin
package be.jaspersavels.sinnersmenu.widget

import android.content.Intent
import android.widget.RemoteViewsService

class BigWidgetViewsService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        val prefsManager = be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager(applicationContext)
        return BigWidgetViewsFactory(this, prefsManager)
    }
}
```

- [ ] **Step 2: Register in AndroidManifest.xml**

Add inside `<application>` before the `</application>` closing tag:

```xml
<service
    android:name=".widget.BigWidgetViewsService"
    android:exported="false"
    android:permission="android.permission.BIND_REMOTEVIEWS" />
```

- [ ] **Step 3: Run test**

Run: `./gradlew :app:compileDebugKotlin 2>&1 | grep -E "error|BUILD"`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

---

## Task 7: Update widget_big.xml to use StackView

**Files:**
- Modify: `app/src/main/res/layout/widget_big.xml`

- [ ] **Step 1: Replace widget_big.xml content**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="12dp"
    android:background="@drawable/widget_background">

    <TextView
        android:id="@+id/widget_header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text=""
        android:textSize="16sp"
        android:textStyle="bold"
        android:textColor="#FA6432" />

    <View
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:layout_marginTop="6dp"
        android:layout_marginBottom="8dp"
        android:background="#EEEEEE" />

    <StackView
        android:id="@+id/widget_stack_view"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:loopViews="true" />

    <TextView
        android:id="@+id/widget_empty"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:gravity="center"
        android:text="Geen menu beschikbaar"
        android:textSize="12sp"
        android:textColor="#757575"
        android:visibility="gone" />

</LinearLayout>
```

- [ ] **Step 2: Run test**

Run: `./gradlew :app:compileDebugKotlin 2>&1 | grep -E "error|BUILD"`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

---

## Task 8: Create WidgetConfigActivity for per-widget campus/language selection

**Files:**
- Create: `app/src/main/java/.../widget/WidgetConfigActivity.kt`
- Create: `app/src/main/res/layout/widget_config_activity.xml`
- Modify: `app/src/main/AndroidManifest.xml`
- Modify: `app/src/main/res/xml/widget_big_info.xml` — add `android:configure`
- Modify: `app/src/main/res/values/strings.xml`

- [ ] **Step 1: Create widget_config_activity.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="24dp"
    android:background="#FAFAFA">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Widget Configureren"
        android:textSize="20sp"
        android:textStyle="bold"
        android:textColor="#FA6432" />

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Kies je campus:"
        android:textSize="14sp" />

    <Spinner
        android:id="@+id/config_location_spinner"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp" />

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:text="Kies je taal:"
        android:textSize="14sp" />

    <Spinner
        android:id="@+id/config_language_spinner"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp" />

    <Button
        android:id="@+id/config_confirm_button"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="24dp"
        android:text="Widget toevoegen" />

</LinearLayout>
```

- [ ] **Step 2: Create WidgetConfigActivity.kt**

```kotlin
package be.jaspersavels.sinnersmenu.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import be.jaspersavels.sinnersmenu.R
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager

class WidgetConfigActivity : Activity() {

    private var selectedLocation: String = ""
    private var selectedLanguage: String = "nl"
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    private val locations = listOf(
        "Geel" to "Geel",
        "Turnhout" to "Turnhout",
        "Vorselaar" to "Vorselaar",
        "Lier" to "Lier",
        "Mechelen" to "Mechelen",
        "De%20Nayer" to "De Nayer",
        "Antwerpen" to "Antwerpen"
    )
    private val languages = listOf("nl" to "Nederlands", "en" to "English")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setContentView(R.layout.widget_config_activity)

        val prefsManager = PreferencesManager(this)
        selectedLocation = prefsManager.location.ifEmpty { "De%20Nayer" }
        selectedLanguage = prefsManager.language.ifEmpty { "nl" }

        val locationSpinner = findViewById<Spinner>(R.id.config_location_spinner)
        val languageSpinner = findViewById<Spinner>(R.id.config_language_spinner)
        val confirmButton = findViewById<Button>(R.id.config_confirm_button)

        locationSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            locations.map { it.second }
        )
        locationSpinner.setSelection(locations.indexOfFirst { it.first == selectedLocation }.coerceAtLeast(0))
        locationSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedLocation = locations[position].first
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        languageSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            languages.map { it.second }
        )
        languageSpinner.setSelection(languages.indexOfFirst { it.first == selectedLanguage }.coerceAtLeast(0))
        languageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedLanguage = languages[position].first
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        confirmButton.setOnClickListener {
            val prefs = PreferencesManager(this)
            prefs.location = selectedLocation
            prefs.language = selectedLanguage

            BigWidgetProvider.updateAppWidget(this, AppWidgetManager.getInstance(this), appWidgetId)

            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(RESULT_OK, resultValue)
            finish()
        }
    }
}
```

- [ ] **Step 3: Update widget_big_info.xml — add configure attribute**

```xml
android:configure="be.jaspersavels.sinnersmenu.widget.WidgetConfigActivity"
```

Add this after `android:widgetCategory="home_screen" />` (put it inside the tag, before the closing `/>`).

- [ ] **Step 4: Update strings.xml**

```xml
<string name="widget_config_activity">Widget Configureren</string>
```

- [ ] **Step 5: Run test**

Run: `./gradlew :app:compileDebugKotlin 2>&1 | grep -E "error|BUILD"`
Expected: BUILD SUCCESSFUL

- [ ] **Step 6: Commit**

---

## Task 9: Update WidgetUpdateWorker to update big widget on language/location change

**Files:**
- Modify: `app/src/main/java/.../widget/WidgetUpdateWorker.kt`

Currently `triggerWidgetUpdate` sends broadcast only for `SmallWidgetProvider`. Need to also broadcast for `BigWidgetProvider` AND pass updated preference data.

**Note:** The alarm-based refresh already calls `triggerWidgetUpdate`. After Task 8 (WidgetConfigActivity), each widget stores its own campus/language in SharedPreferences keyed by widget ID. However, the existing `PreferencesManager` uses a single global key. For the big widget to update when the user changes settings in the app, we need to broadcast an update signal whenever the user changes their location or language in the Settings screen.

- [ ] **Step 1: Update WidgetUpdateWorker.triggerWidgetUpdate() to include BigWidgetProvider**

```kotlin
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
```

- [ ] **Step 2: Add a public method to schedule immediate widget refresh**

```kotlin
fun requestWidgetRefresh(context: Context) {
    triggerWidgetUpdate(context)
}
```

- [ ] **Step 3: Call requestWidgetRefresh from SettingsScreen when location or language changes**

In `SettingsScreen.kt`, add:

```kotlin
import be.jaspersavels.sinnersmenu.widget.WidgetUpdateWorker
```

And inside the `DropdownMenuItem` onClick for location:
```kotlin
WidgetUpdateWorker.requestWidgetRefresh(context)
```

And inside the `DropdownMenuItem` onClick for language:
```kotlin
WidgetUpdateWorker.requestWidgetRefresh(context)
```

- [ ] **Step 4: Run test**

Run: `./gradlew :app:compileDebugKotlin 2>&1 | grep -E "error|BUILD"`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

---

## Self-Review Checklist

1. **Spec coverage:**
   - [ ] Dynamic ALL categories (not hardcoded 3): Task 2 — `getBigWidgetData()` iterates all categories
   - [ ] Current day only: Task 2 — uses `LocalDate.now().dayOfWeek`
   - [ ] Auto-updates on location/language change: Task 9 — WidgetUpdateWorker broadcast + SettingsScreen calls refresh
   - [ ] Lier empty handled: Task 2 — `if (itemText.isNotBlank())` filters empty items
   - [ ] English fallback: Task 2 — `getDescription()` already has English fallback

2. **Placeholder scan:** No "TBD", "TODO", or placeholder code found

3. **Type consistency:** `CategoryWidgetItem` used consistently in Tasks 1, 2, 4

4. **Missing pieces:** None identified

---

**Plan complete.** Two execution options:

**1. Subagent-Driven (recommended)** — I dispatch a fresh subagent per task, review between tasks, fast iteration

**2. Inline Execution** — Execute tasks in this session using executing-plans, batch execution with checkpoints

**Which approach?**