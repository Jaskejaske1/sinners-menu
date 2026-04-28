package be.jaspersavels.sinnersmenu.data.cache

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import be.jaspersavels.sinnersmenu.data.api.MenuApiResponse
import be.jaspersavels.sinnersmenu.data.api.MealItemDto
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.domain.model.Category
import be.jaspersavels.sinnersmenu.domain.model.DayMenu
import be.jaspersavels.sinnersmenu.domain.model.MenuItem
import be.jaspersavels.sinnersmenu.domain.model.MenuWeek

class MenuCache(
    private val prefsManager: PreferencesManager,
    private val gson: Gson = Gson()
) {

    fun cacheMenu(apiResponse: List<MenuApiResponse>) {
        val json = gson.toJson(apiResponse)
        prefsManager.cachedMenuJson = json
        prefsManager.lastCacheTimestamp = System.currentTimeMillis()
    }

    fun getCachedMenu(): MenuWeek? {
        val json = prefsManager.cachedMenuJson
        if (json.isEmpty()) return null
        return try {
            val type = object : TypeToken<List<MenuApiResponse>>() {}.type
            val responses: List<MenuApiResponse> = gson.fromJson(json, type)
            responses.firstOrNull()?.toMenuWeek()
        } catch (e: Exception) {
            null
        }
    }

    private fun MenuApiResponse.toMenuWeek(): MenuWeek {
        val items = this.items.mapValues { (_, dayItems) ->
            DayMenu(
                monday = dayItems.monday?.toMenuItem(),
                tuesday = dayItems.tuesday?.toMenuItem(),
                wednesday = dayItems.wednesday?.toMenuItem(),
                thursday = dayItems.thursday?.toMenuItem(),
                friday = dayItems.friday?.toMenuItem()
            )
        }
        val categories = this.categories.mapValues { (_, dto) ->
            Category(dto.id, dto.nameNL, dto.nameEN)
        }
        return MenuWeek(
            items = items,
            categories = categories,
            startDate = this.startDate,
            endDate = this.endDate,
            weekNr = this.weekNr,
            kitchenDescription = this.kitchen.description,
            kitchenCampus = this.kitchen.campus
        )
    }

    private fun MealItemDto.toMenuItem(): MenuItem {
        return MenuItem(
            shortDescriptionNL = this.shortDescriptionNL,
            shortDescriptionEN = this.shortDescriptionEN,
            category = Category(
                this.category.id,
                this.category.nameNL,
                this.category.nameEN
            ),
            choiceGroups = this.choiceGroups
        )
    }
}
