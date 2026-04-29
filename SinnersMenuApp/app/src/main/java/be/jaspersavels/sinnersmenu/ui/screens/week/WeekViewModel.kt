package be.jaspersavels.sinnersmenu.ui.screens.week

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import be.jaspersavels.sinnersmenu.data.api.RetrofitClient
import be.jaspersavels.sinnersmenu.data.cache.MenuCache
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.data.repository.MenuRepositoryImpl
import be.jaspersavels.sinnersmenu.domain.model.DayMenu
import be.jaspersavels.sinnersmenu.domain.model.MenuItem
import be.jaspersavels.sinnersmenu.domain.model.MenuWeek
import be.jaspersavels.sinnersmenu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek

data class WeekUiState(
    val isLoading: Boolean = true,
    val menuWeek: MenuWeek? = null,
    val error: String? = null,
    val language: String = "nl",
    val expandedCategories: Set<String> = emptySet()
)

class WeekViewModel(
    private val repository: MenuRepository,
    private val location: String,
    private val language: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeekUiState(language = language))
    val uiState: StateFlow<WeekUiState> = _uiState

    init {
        loadMenu()
    }

    fun loadMenu(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.getMenu(location, forceRefresh)
            result.onSuccess { menu ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    menuWeek = menu,
                    expandedCategories = menu.categories.keys
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun toggleCategory(categoryId: String) {
        val current = _uiState.value.expandedCategories
        _uiState.value = _uiState.value.copy(
            expandedCategories = if (categoryId in current) current - categoryId else current + categoryId
        )
    }

    fun getDayDescription(dayMenu: DayMenu?, day: DayOfWeek): String {
        if (dayMenu == null) return "—"
        val item = when (day) {
            DayOfWeek.MONDAY -> dayMenu.monday
            DayOfWeek.TUESDAY -> dayMenu.tuesday
            DayOfWeek.WEDNESDAY -> dayMenu.wednesday
            DayOfWeek.THURSDAY -> dayMenu.thursday
            DayOfWeek.FRIDAY -> dayMenu.friday
            else -> null
        }
        return item?.let {
            if (language == "nl") it.shortDescriptionNL ?: "" else it.shortDescriptionEN ?: it.shortDescriptionNL ?: ""
        } ?: "—"
    }

    fun getDayItems(menuWeek: MenuWeek, day: DayOfWeek): List<DayItemEntry> {
        return menuWeek.items.mapNotNull { (categoryId, dayMenu) ->
            val item = when (day) {
                DayOfWeek.MONDAY -> dayMenu.monday
                DayOfWeek.TUESDAY -> dayMenu.tuesday
                DayOfWeek.WEDNESDAY -> dayMenu.wednesday
                DayOfWeek.THURSDAY -> dayMenu.thursday
                DayOfWeek.FRIDAY -> dayMenu.friday
                else -> null
            }
            if (item != null) {
                val catName = if (language == "nl") {
                    menuWeek.categories[categoryId]?.nameNL ?: ""
                } else {
                    menuWeek.categories[categoryId]?.nameEN ?: ""
                }
                val desc = if (language == "nl") {
                    item.shortDescriptionNL ?: ""
                } else {
                    item.shortDescriptionEN ?: item.shortDescriptionNL ?: ""
                }
                DayItemEntry(catName, desc)
            } else null
        }
    }
}

class WeekViewModelFactory(
    private val repository: MenuRepository,
    private val location: String,
    private val language: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return WeekViewModel(repository, location, language) as T
    }
}