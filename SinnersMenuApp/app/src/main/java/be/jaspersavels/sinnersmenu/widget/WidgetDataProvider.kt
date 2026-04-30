package be.jaspersavels.sinnersmenu.widget

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import be.jaspersavels.sinnersmenu.data.api.MenuApiResponse
import be.jaspersavels.sinnersmenu.data.api.MealItemDto
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.domain.model.Category
import be.jaspersavels.sinnersmenu.domain.model.DayMenu
import be.jaspersavels.sinnersmenu.domain.model.MenuItem
import be.jaspersavels.sinnersmenu.domain.model.MenuWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.DayOfWeek

class WidgetDataProvider(
    private val context: Context,
    private val preferencesManager: PreferencesManager
) {

    private val gson = Gson()

    fun getSmallWidgetData(): SmallWidgetData {
        val cached = getCachedMenu() ?: return SmallWidgetData()
        val language = preferencesManager.language
        val today = LocalDate.now().dayOfWeek

        val categories = cached.categories
        val items = cached.items

        val lunchCatId = categories.entries.find { it.value.nameNL == "Lunch van de dag" }?.key
        val suggestionCatId = categories.entries.find { it.value.nameEN == "Suggestion menu" }?.key

        val dayMenu = getDayMenuMap(items, today)

        return SmallWidgetData(
            lunchItem = dayMenu[lunchCatId]?.let { getDescription(it, language) } ?: "",
            suggestionItem = dayMenu[suggestionCatId]?.let { getDescription(it, language) } ?: ""
        )
    }

    fun getBigWidgetData(): BigWidgetData {
        val cached = getCachedMenu() ?: return BigWidgetData()
        val language = preferencesManager.language
        val today = LocalDate.now().dayOfWeek
        val todayDate = LocalDate.now()

        val dayAbbrev = today.getDutchDayAbbreviation()
        val header = "${cached.kitchenDescription} — $dayAbbrev ${todayDate.format(java.time.format.DateTimeFormatter.ofPattern("d/M"))}"

        val categories = cached.categories
        val items = cached.items
        val dayMenu = getDayMenuMap(items, today)

        val soupCatId = categories.entries.find { it.value.nameNL == "Soep" }?.key
        val lunchCatId = categories.entries.find { it.value.nameNL == "Lunch van de dag" }?.key
        val suggestionCatId = categories.entries.find { it.value.nameEN == "Suggestion menu" }?.key

        return BigWidgetData(
            header = header,
            soupItem = soupCatId?.let { dayMenu[it]?.let { item -> getDescription(item, language) } } ?: "",
            lunchItem = lunchCatId?.let { dayMenu[it]?.let { item -> getDescription(item, language) } } ?: "",
            suggestionItem = suggestionCatId?.let { dayMenu[it]?.let { item -> getDescription(item, language) } } ?: ""
        )
    }

    private fun getDescription(item: MenuItem, language: String): String {
        return if (language == "nl") item.shortDescriptionNL ?: "" else item.shortDescriptionEN ?: item.shortDescriptionNL ?: ""
    }

    private fun getDayMenuMap(
        items: Map<String, DayMenu>,
        day: DayOfWeek
    ): Map<String, MenuItem?> {
        return items.mapValues { (_, dayMenu) ->
            when (day) {
                DayOfWeek.MONDAY -> dayMenu.monday
                DayOfWeek.TUESDAY -> dayMenu.tuesday
                DayOfWeek.WEDNESDAY -> dayMenu.wednesday
                DayOfWeek.THURSDAY -> dayMenu.thursday
                DayOfWeek.FRIDAY -> dayMenu.friday
                else -> null
            }
        }
    }

    private fun getCachedMenu(): MenuWeek? {
        val json = preferencesManager.cachedMenuJson
        if (json.isEmpty()) return null
        return try {
            val type = object : TypeToken<List<MenuApiResponse>>() {}.type
            val responses: List<MenuApiResponse> = gson.fromJson(json, type)
            val apiResp = responses.firstOrNull() ?: return null

            val items = apiResp.items.mapValues { (_, dayItems) ->
                DayMenu(
                    monday = dayItems.monday?.toMenuItem(),
                    tuesday = dayItems.tuesday?.toMenuItem(),
                    wednesday = dayItems.wednesday?.toMenuItem(),
                    thursday = dayItems.thursday?.toMenuItem(),
                    friday = dayItems.friday?.toMenuItem()
                )
            }
            val categories = apiResp.categories.mapValues { (_, dto) ->
                Category(dto.id, dto.nameNL, dto.nameEN)
            }
            MenuWeek(
                items = items,
                categories = categories,
                startDate = apiResp.startDate,
                endDate = apiResp.endDate,
                weekNr = apiResp.weekNr,
                kitchenDescription = apiResp.kitchen.description,
                kitchenCampus = apiResp.kitchen.campus
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun MealItemDto.toMenuItem(): MenuItem {
        return MenuItem(
            shortDescriptionNL = this.shortDescriptionNL,
            shortDescriptionEN = this.shortDescriptionEN,
            category = Category(this.category.id, this.category.nameNL, this.category.nameEN),
            choiceGroups = this.choiceGroups
        )
    }

    private fun DayOfWeek.getDutchDayAbbreviation(): String = when (this) {
        DayOfWeek.MONDAY -> "Ma"
        DayOfWeek.TUESDAY -> "Di"
        DayOfWeek.WEDNESDAY -> "Wo"
        DayOfWeek.THURSDAY -> "Do"
        DayOfWeek.FRIDAY -> "Vr"
        else -> ""
    }
}

data class SmallWidgetData(
    val lunchItem: String = "",
    val suggestionItem: String = ""
)

data class BigWidgetData(
    val header: String = "",
    val soupItem: String = "",
    val lunchItem: String = "",
    val suggestionItem: String = ""
)

data class CategoryWidgetItem(
    val label: String,
    val itemText: String
)
