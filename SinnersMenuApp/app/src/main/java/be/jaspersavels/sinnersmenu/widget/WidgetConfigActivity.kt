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
