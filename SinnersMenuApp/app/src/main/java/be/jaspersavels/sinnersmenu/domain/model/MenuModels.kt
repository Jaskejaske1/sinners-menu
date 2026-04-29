package be.jaspersavels.sinnersmenu.domain.model

data class Category(
    val id: String,
    val nameNL: String,
    val nameEN: String
)

data class MenuItem(
    val shortDescriptionNL: String?,
    val shortDescriptionEN: String?,
    val category: Category,
    val choiceGroups: List<String> = emptyList()
)

data class DayMenu(
    val monday: MenuItem?,
    val tuesday: MenuItem?,
    val wednesday: MenuItem?,
    val thursday: MenuItem?,
    val friday: MenuItem?
)

data class MenuWeek(
    val items: Map<String, DayMenu>,  // categoryId -> DayMenu
    val categories: Map<String, Category>,
    val startDate: String,
    val endDate: String,
    val weekNr: Int,
    val kitchenDescription: String,
    val kitchenCampus: String
)

data class UserSettings(
    val location: String,
    val language: String  // "nl" or "en"
)
